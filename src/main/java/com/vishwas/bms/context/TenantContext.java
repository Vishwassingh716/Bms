package com.vishwas.bms.context;

public final class TenantContext {

    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    public static void setTenant(String tenantCode){
        CURRENT.set(tenantCode);
    }

    public static String getTenant(){
        return CURRENT.get();
    }

    public static void clear(){
        CURRENT.remove();
    }
}
