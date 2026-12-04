package com.virtualapppubg.client.hook.patchs.account;

import android.accounts.Account;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.b;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

public class Hook_RemoveAccountExplicitly extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "removeAccountExplicitly";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws InterruptedException {
        final Account account = (Account) objArr[0];
        final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        new Thread(new Runnable() { // from class: com.virtualapppubg.client.hook.patchs.account.Hook_RemoveAccountExplicitly.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    b bVar = b.b;
                    bVar.b().removeAccount(new IAccountManagerResponse.Stub() { // from class: com.virtualapppubg.client.hook.patchs.account.Hook_RemoveAccountExplicitly.1.1
                        @Override // android.accounts.IAccountManagerResponse
                        public void onError(int i, String str) {
                        }

                        @Override // android.accounts.IAccountManagerResponse
                        public void onResult(Bundle bundle) {
                            atomicBoolean.set(true);
                        }
                    }, account);
                } catch (RemoteException unused) {
                }
                countDownLatch.countDown();
            }
        }).start();
        countDownLatch.await();
        return Boolean.valueOf(atomicBoolean.get());
    }
}
