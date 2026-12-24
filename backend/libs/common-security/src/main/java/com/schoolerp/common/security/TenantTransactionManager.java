package com.schoolerp.common.security;

import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.orm.jpa.EntityManagerHolder;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class TenantTransactionManager extends JpaTransactionManager {

    private static final Logger log = LoggerFactory.getLogger(TenantTransactionManager.class);

    public TenantTransactionManager(EntityManagerFactory emf) {
        super(emf);
        log.info("TenantTransactionManager initialized for PostgreSQL Row-Level Security");
    }

    @Override
    protected void doBegin(Object tx, TransactionDefinition def) {
        super.doBegin(tx, def);
        TenantContext.get().ifPresent(tenantId -> {
            EntityManagerHolder holder = (EntityManagerHolder) TransactionSynchronizationManager
                    .getResource(obtainEntityManagerFactory());
            if (holder == null) {
                log.warn("No EntityManagerHolder bound in TenantTransactionManager.doBegin for tenant {}", tenantId);
                return;
            }
            holder.getEntityManager()
                    .createNativeQuery("select set_config('app.tenant_id', :t, true)")
                    .setParameter("t", tenantId.toString())
                    .getSingleResult();
        });
    }
}
