package com.schoolerp.common.security;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.orm.jpa.EntityManagerHolder;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class TenantTransactionManager extends JpaTransactionManager {

    public TenantTransactionManager(EntityManagerFactory emf) {
        super(emf);
    }

    @Override
    protected void doBegin(Object tx, TransactionDefinition def) {
        super.doBegin(tx, def);
        TenantContext.get().ifPresent(tenantId -> {
            EntityManagerHolder holder = (EntityManagerHolder) TransactionSynchronizationManager
                    .getResource(obtainEntityManagerFactory());
            if (holder != null) {
                holder.getEntityManager()
                        .createNativeQuery("select set_config('app.tenant_id', :t, true)")
                        .setParameter("t", tenantId.toString())
                        .getSingleResult();
            }
        });
    }
}
