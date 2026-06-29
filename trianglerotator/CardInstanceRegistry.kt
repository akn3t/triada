package com.myname.trianglerotator

/**
 * Глобальный реестр всех CardInstance в игре.
 * Позволяет найти CardInstance по его instanceId из любого места.
 */
object CardInstanceRegistry {
    private val instances = mutableMapOf<Long, CardInstance>()

    fun register(instance: CardInstance) {
        instances[instance.instanceId] = instance
    }

    fun unregister(instanceId: Long) {
        instances.remove(instanceId)
    }

    fun getInstance(instanceId: Long): CardInstance? {
        return instances[instanceId]
    }

    fun clear() {
        instances.clear()
    }
}