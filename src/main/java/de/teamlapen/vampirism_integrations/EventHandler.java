package de.teamlapen.vampirism_integrations;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EventHandler {

    private final static Logger LOGGER = LogManager.getLogger();

//    @SubscribeEvent
//    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
//        boolean isAdminLikePlayer = !ServerLifecycleHooks.getCurrentServer().isDedicatedServer() || UtilLib.isPlayerOp(event.getEntity());
//
//        if (isAdminLikePlayer && event.getEntity().getRandom().nextInt(4) == 0) {
//            List<IModCompat> list = VampirismIntegrationsMod.instance.compatLoader.getIncompatibleCompats();
//            for (IModCompat m : list) {
//                Optional<? extends ModContainer> mod = ModList.get().getModContainerById(m.getModID());
//                mod.ifPresent(modcontainer -> event.getEntity().displayClientMessage(Component.literal(String.format("Could not load Vampirism mod compat for %s because version %s is incompatible (Accepted %s)", m.getModID(), modcontainer.getModInfo().getVersion(), m.getAcceptedVersionRange())), false));
//            }
//        }
//
//
//    }
}
