package com.jimramsay.way2wayfabric

import net.blay09.mods.balm.api.Balm
import net.blay09.mods.waystones.Waystones
import net.blay09.mods.waystones.api.Waystone
import net.blay09.mods.waystones.api.event.WaystoneRemoveReceivedEvent
import net.blay09.mods.waystones.api.event.WaystoneRemovedEvent
import net.blay09.mods.waystones.api.event.WaystoneUpdateReceivedEvent
import net.blay09.mods.waystones.api.event.WaystonesListReceivedEvent
import net.fabricmc.loader.api.FabricLoader
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

fun Waystone.generic(modIdx: Int): GenericWaystone {
    val pos = this.pos.up(2)
    return GenericWaystone(pos, name.string, dimension.value.path, modIdx)
}

object BlayWaystones : IWaystoneProvider {
    override val isPresent: Boolean
        get() = FabricLoader.getInstance().isModLoaded(Waystones.MOD_ID)

    override var modIdx: Int = -1
    private val knownByType = ConcurrentHashMap<String, ConcurrentHashMap<UUID, GenericWaystone>>()

    override fun register(handler: IWay2WayHandler) {
        Balm.getEvents().onEvent(WaystonesListReceivedEvent::class.java, { event ->
            val byId = ConcurrentHashMap<UUID, GenericWaystone>()
            event.waystones.forEach { waystone ->
                byId[waystone.waystoneUid] = waystone.generic(modIdx)
            }
            knownByType[event.waystoneType.toString()] = byId
            handler.syncAllWaystones(knownByType.values.flatMap { it.values }, modIdx)
        })
        Balm.getEvents().onEvent(WaystoneUpdateReceivedEvent::class.java, { event ->
            val waystone = event.waystone
            knownByType.computeIfAbsent(waystone.waystoneType.toString()) { ConcurrentHashMap() }[
                waystone.waystoneUid,
            ] = waystone.generic(modIdx)
            handler.syncWaystone(waystone.generic(modIdx))
        })
        Balm.getEvents().onEvent(WaystoneRemovedEvent::class.java, { event ->
            val waystone = event.waystone
            knownByType[waystone.waystoneType.toString()]?.remove(waystone.waystoneUid)
            handler.removeWaystone(waystone.generic(modIdx))
        })
        Balm.getEvents().onEvent(WaystoneRemoveReceivedEvent::class.java, { event ->
            val waystone = knownByType[event.waystoneType.toString()]?.remove(event.waystoneId)
            if (waystone != null) {
                handler.removeWaystone(waystone)
            }
        })
    }
}
