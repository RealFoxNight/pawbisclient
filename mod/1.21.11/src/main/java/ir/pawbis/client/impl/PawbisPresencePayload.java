package ir.pawbis.client.impl;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** pawbisclient:presence, an empty message that marks a player as using Pawbis Client to servers that listen for it. */
public record PawbisPresencePayload() implements CustomPacketPayload {
	public static final Type<PawbisPresencePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("pawbisclient", "presence"));
	public static final StreamCodec<FriendlyByteBuf, PawbisPresencePayload> CODEC = StreamCodec.unit(new PawbisPresencePayload());

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
