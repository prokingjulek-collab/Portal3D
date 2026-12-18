package pl.poznajwagrowiec.portal3d;

import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;
import java.lang.reflect.Method;
import java.util.*;

public final class Portal3D extends JavaPlugin implements Listener {
    private final Set<UUID> running = new HashSet<>();
    @Override public void onEnable() { getServer().getPluginManager().registerEvents(this, this); getLogger().info("Portal3D wlaczony. Test: /portal3d"); }
    @Override public void onDisable() { running.clear(); }

    @EventHandler public void onInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        Object holder = event.getInventory().getHolder();
        if (holder == null || !holder.getClass().getName().contains("SpinAnimationHolder")) return;
        if (!running.add(player.getUniqueId())) return;
        new BukkitRunnable() {
            int ticks = 0;
            @Override public void run() {
                if (!player.isOnline() || !player.getOpenInventory().getTopInventory().equals(event.getInventory())) { running.remove(player.getUniqueId()); cancel(); return; }
                ticks++;
                if (ticks % 5 == 0) {
                    ItemStack win = readWinningItem(holder);
                    if (win != null && !win.getType().isAir()) {
                        running.remove(player.getUniqueId()); cancel(); playPortal(player, win.clone());
                    }
                }
                if (ticks > 20 * 90) { running.remove(player.getUniqueId()); cancel(); }
            }
        }.runTaskTimer(this, 1L, 1L);
    }

    private ItemStack readWinningItem(Object holder) {
        for (String methodName : List.of("getWinItem", "getWinnerItemCase")) {
            try {
                Method m = holder.getClass().getMethod(methodName); Object value = m.invoke(holder);
                if (value instanceof ItemStack stack) return stack;
                if (value != null) { Method item = value.getClass().getMethod("getItemStack"); Object stack = item.invoke(value); if (stack instanceof ItemStack s) return s; }
            } catch (ReflectiveOperationException ignored) { }
        }
        return null;
    }

    private void playPortal(Player p, ItemStack prize) {
        Location base = p.getLocation().add(0, 1.2, 0); World w = p.getWorld();
        ItemDisplay display = w.spawn(base, ItemDisplay.class, d -> { d.setItemStack(prize); d.setBillboard(Display.Billboard.CENTER); d.setTransformation(new Transformation(new Vector3f(), new AxisAngle4f(0,0,1,0), new Vector3f(.35f,.35f,.35f), new AxisAngle4f(0,0,1,0))); });
        new BukkitRunnable() { int t=0; @Override public void run() {
            if (!p.isOnline() || !display.isValid()) { display.remove(); cancel(); return; }
            t++; Location center=p.getLocation().add(0,1.2,0); double radius=1.0 + (t<35 ? t/70.0 : (t<75 ? .5 : .5));
            for(int i=0;i<8;i++){ double a=Math.toRadians(t*13+i*45); Location q=center.clone().add(Math.cos(a)*radius,Math.sin(a)*.75,Math.sin(a)*radius);
                w.spawnParticle(Particle.PORTAL,q,2,.02,.02,.02,.01); w.spawnParticle(Particle.WITCH,q,1,0,0,0,0); }
            display.teleport(center.clone().add(Math.cos(Math.toRadians(t*9))*.3,Math.sin(Math.toRadians(t*12))*.25,0));
            if(t==80){ w.spawnParticle(Particle.FLASH,center,1); w.spawnParticle(Particle.END_ROD,center,45,.45,.45,.45,.04); p.playSound(center,Sound.ENTITY_PLAYER_LEVELUP,1f,1f); display.setTransformation(new Transformation(new Vector3f(),new AxisAngle4f(0,0,1,0),new Vector3f(.9f,.9f,.9f),new AxisAngle4f(0,0,1,0))); }
            if(t>=120){display.remove(); cancel();}
        }}.runTaskTimer(this,1L,1L);
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) { sender.sendMessage("Komenda tylko dla gracza."); return true; }
        ItemStack test = new ItemStack(Material.DIAMOND); playPortal(p,test); p.sendMessage(ChatColor.GREEN+"Test portalu 3D uruchomiony."); return true;
    }
}
