#!/bin/bash
# ============================================================
# Usage : ./build-and-deploy.sh [demo|prod|all] [version]
# Exemple : ./build-and-deploy.sh demo v1.0.1
# ============================================================

set -e

PROFILE=${1:-all}
VERSION=${2:-v1.0.0}
IMAGE_NAME="artis/artis-metier"
NAMESPACE="artis"

echo "=============================="
echo " artis-metier  |  $VERSION"
echo " Profil : $PROFILE"
echo "=============================="

# Etape 1 : Creer le secret si inexistant (ne remplace pas un secret existant)
if ! kubectl get secret artis-db-secret -n "$NAMESPACE" &>/dev/null; then
  echo "[!] Secret artis-db-secret absent."
  read -rsp "    Mot de passe PostgreSQL : " PG_PASS
  echo ""
  kubectl create secret generic artis-db-secret \
    --namespace="$NAMESPACE" \
    --from-literal=postgres-password="$PG_PASS"
  echo "    Secret cree."
fi

# Etape 2 : Build Maven
echo "[1/4] Build Maven..."
./mvnw package -DskipTests -B

# Etape 3 : Build image Docker dans Minikube
echo "[2/4] Docker build -> Minikube ($IMAGE_NAME:$VERSION)..."
eval $(minikube docker-env)
docker build -t "$IMAGE_NAME:$VERSION" .

# Etape 4 : Apply ConfigMaps + Service
echo "[3/4] Apply ConfigMaps + Service..."
kubectl apply -f k8s/artis-metier/configmap-demo.yaml
kubectl apply -f k8s/artis-metier/configmap-prod.yaml
kubectl apply -f k8s/artis-metier/service.yaml

# Etape 5 : Update tag dans les deployments + apply
echo "[4/4] Deploy..."

deploy() {
  local PROFILE_NAME=$1
  local DEPLOYMENT_FILE="k8s/artis-metier/deployment-${PROFILE_NAME}.yaml"

  # Remplace le tag de l'image dans le fichier avant d'appliquer
  sed "s|artis/artis-metier:.*|artis/artis-metier:${VERSION}|g" "$DEPLOYMENT_FILE" \
    | kubectl apply -f -

  kubectl rollout status "deployment/artis-metier-${PROFILE_NAME}" \
    -n "$NAMESPACE" --timeout=120s \
    || { echo "[ERREUR] Rollback $PROFILE_NAME..."; \
         kubectl rollout undo "deployment/artis-metier-${PROFILE_NAME}" -n "$NAMESPACE"; \
         exit 1; }

  echo "  -> $PROFILE_NAME OK"
}

[ "$PROFILE" = "demo" ] || [ "$PROFILE" = "all" ] && deploy demo
[ "$PROFILE" = "prod" ] || [ "$PROFILE" = "all" ] && deploy prod

echo ""
echo "=============================="
echo " Deploy $VERSION termine !"
echo "=============================="
kubectl get pods -n "$NAMESPACE" -l app=artis-metier