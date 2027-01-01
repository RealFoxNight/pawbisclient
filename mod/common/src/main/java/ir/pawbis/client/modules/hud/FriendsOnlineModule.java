package ir.pawbis.client.modules.hud;

import ir.pawbis.client.account.LauncherBridge;
import ir.pawbis.client.module.Category;
import ir.pawbis.client.module.TextHudModule;
import ir.pawbis.client.social.PawbisSocial;

import java.util.ArrayList;
import java.util.List;

/** How many Pawbis friends are online, with a short note when one comes online or leaves. */
public class FriendsOnlineModule extends TextHudModule {
	private static final long NOTE_FOR = 5000;

	public FriendsOnlineModule() {
		super("friends_online", "Friends Online", "How many of your Pawbis friends are online.", Category.SOCIAL, false, 4, 44);
	}

	@Override
	public String unavailableReason() {
		return LauncherBridge.available() ? null : "Start the game from the Pawbis launcher to see your friends.";
	}

	@Override
	public boolean hasContent() {
		return PawbisSocial.friendsKnown();
	}

	@Override
	protected List<String> lines(boolean preview) {
		List<String> l = new ArrayList<String>(2);
		int n = PawbisSocial.friendsKnown() ? PawbisSocial.onlineFriends() : preview ? 3 : 0;
		l.add("§a●§r " + (n == 1 ? "1 friend online" : n + " friends online"));
		PawbisSocial.Note note = PawbisSocial.friendNote();
		if (note != null && System.currentTimeMillis() - note.at < NOTE_FOR) l.add("§7" + note.text);
		else if (preview && !PawbisSocial.friendsKnown()) l.add("§7Steve is online");
		return l;
	}
}
