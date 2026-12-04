package com.virtualapppubg.client.hook.patchs.notification;

class Hook_EnqueueNotificationWithTag extends Hook_EnqueueNotification {
    @Override // com.virtualapppubg.client.hook.patchs.notification.Hook_EnqueueNotification, com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "enqueueNotificationWithTag";
    }
}
