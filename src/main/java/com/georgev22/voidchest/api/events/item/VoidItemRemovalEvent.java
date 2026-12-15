package com.georgev22.voidchest.api.events.item;

import com.georgev22.voidchest.api.events.VoidEvent;
import com.georgev22.voidchest.api.storage.model.AbstractVoidChest;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.math.BigInteger;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Fired asynchronously when VoidChest is about to remove items during a sell,
 * purge, collection, or bank deposit operation.
 * <p>
 * This event contains snapshots of the item and locations, so integrations can
 * use them to create visual effects without accessing
 * a live item entity or inventory. The event does not delay or cancel removal.
 * Since it is asynchronous, listeners should use the supplied snapshots instead
 * of reading or changing live world state.
 */
public final class VoidItemRemovalEvent extends VoidEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final ItemStack itemStack;
    private final BigInteger amount;
    private final Reason reason;
    private final Source source;
    private final Location sourceLocation;
    private final Location targetLocation;
    private final int sourceSlot;

    /**
     * Creates a removal event snapshot.
     *
     * @param voidChest      the VoidChest processing the item
     * @param itemStack      the item being removed
     * @param amount         the number of items being removed
     * @param reason         why the items are being removed
     * @param source         whether the item came from a dropped entity or inventory
     * @param sourceLocation the item's origin location
     * @param targetLocation the destination location, if applicable
     * @param sourceSlot     the inventory slot, or {@code -1} for a dropped item
     */
    public VoidItemRemovalEvent(
            @NonNull AbstractVoidChest voidChest,
            @NonNull ItemStack itemStack,
            @NonNull BigInteger amount,
            @NonNull Reason reason,
            @NonNull Source source,
            @NonNull Location sourceLocation,
            @Nullable Location targetLocation,
            int sourceSlot
    ) {
        super(voidChest, true);
        this.itemStack = Objects.requireNonNull(itemStack, "itemStack").clone();
        this.amount = Objects.requireNonNull(amount, "amount");
        this.reason = Objects.requireNonNull(reason, "reason");
        this.source = Objects.requireNonNull(source, "source");
        this.sourceLocation = Objects.requireNonNull(sourceLocation, "sourceLocation").clone();
        this.targetLocation = targetLocation == null ? null : targetLocation.clone();
        this.sourceSlot = sourceSlot;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public @NonNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public @NonNull ItemStack getItemStack() {
        return itemStack.clone();
    }

    /**
     * Returns the amount removed, which can exceed a normal stack size when a
     * stacking integration is active.
     */
    public @NonNull BigInteger getAmount() {
        return amount;
    }

    /**
     * Returns whether the item was collected, sold, purged, or banked.
     */
    public @NonNull Reason getReason() {
        return reason;
    }

    /**
     * Returns whether the item came from a dropped entity or an inventory.
     */
    public @NonNull Source getSource() {
        return source;
    }

    /**
     * Returns a copy of the origin location.
     */
    public @NonNull Location getSourceLocation() {
        return sourceLocation.clone();
    }

    /**
     * Returns a copy of the destination location when one is available.
     */
    public @NonNull Optional<Location> getTargetLocation() {
        return Optional.ofNullable(targetLocation).map(Location::clone);
    }

    /**
     * Returns the source inventory slot, or an empty value for a dropped item.
     */
    public @NonNull OptionalInt getSourceSlot() {
        return source == Source.INVENTORY ? OptionalInt.of(sourceSlot) : OptionalInt.empty();
    }

    public enum Reason {
        COLLECTED,
        SOLD,
        PURGED,
        BANKED
    }

    public enum Source {
        DROPPED_ITEM,
        INVENTORY
    }
}
