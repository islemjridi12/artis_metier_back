package com.userservice.artis_backend.tenant;

public class TenantContext {

    private static final ThreadLocal<String> currentSchema = new ThreadLocal<>();
    private static final ThreadLocal<String> currentDomain = new ThreadLocal<>();
    private static final ThreadLocal<String> currentDatabase = new ThreadLocal<>();

    public static void setSchema(String schema)     { currentSchema.set(schema); }
    public static String getSchema()                { return currentSchema.get(); }

    public static void setDomain(String domain)     { currentDomain.set(domain); }
    public static String getDomain()                { return currentDomain.get(); }

    public static void setDatabase(String database) { currentDatabase.set(database); }
    public static String getDatabase()              { return currentDatabase.get(); }

    public static void clear() {
        currentSchema.remove();
        currentDomain.remove();
        currentDatabase.remove();
    }
}