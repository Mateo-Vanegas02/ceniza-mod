package com.ceniza.gun;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Catálogo completo del arsenal. ARCHIVO GENERADO por gen2/emit_java.py a partir del diseño
 * "Arsenal del mod de zombis": cambia los datos allí y vuelve a generarlo.
 */
public final class GunCatalog {
	public record AmmoDef(String id, String caliber, float damage, int pellets, int stack) {
	}

	public static final List<GunType> GUNS = List.of(
		new GunType("nail_gun", "pis", "imp", "ceniza:nails", 1, 20, 3.0F, 1, 300, 12.0, 0.9F, 0.5F, 40, GunType.ReloadKind.MAG, 1, GunType.Action.SEMI, GunType.Projectile.BULLET, 4.0F, 1.32F, 0.85F, 2.0F, 6.0, 0, false, false, 0, "nail", 0, 10.0F, 250, 0, 25),
		new GunType("pipe_pistol", "pis", "imp", "ceniza:ammo_9mm", 1, 1, 5.0F, 1, 30, 20.0, 1.6F, 0.88F, 50, GunType.ReloadKind.SINGLE, 1, GunType.Action.SINGLE, GunType.Projectile.BULLET, 4.0F, 1.32F, 0.85F, 2.0F, 24.0, 0, false, false, 0, "pipe", 0, 18.0F, 250, 0, 25),
		new GunType("sport_pistol_22", "pis", "civ", "ceniza:ammo_22lr", 1, 10, 3.0F, 1, 400, 30.0, 0.9F, 0.5F, 32, GunType.ReloadKind.MAG, 1, GunType.Action.SEMI, GunType.Projectile.BULLET, 2.5F, 0.6F, 0.85F, 2.0F, 12.0, 0, false, false, 47, "small", 0, 16.0F, 1500, 0, 25),
		new GunType("compact_pistol", "pis", "civ", "ceniza:ammo_9mm", 1, 12, 5.0F, 1, 400, 30.0, 1.6F, 0.88F, 30, GunType.ReloadKind.MAG, 1, GunType.Action.SEMI, GunType.Projectile.BULLET, 2.5F, 0.6F, 0.85F, 2.0F, 28.0, 0, false, false, 47, "pistol", 0, 18.0F, 1500, 0, 25),
		new GunType("service_pistol", "pis", "civ", "ceniza:ammo_9mm", 1, 17, 5.0F, 1, 450, 35.0, 1.6F, 0.88F, 32, GunType.ReloadKind.MAG, 1, GunType.Action.SEMI, GunType.Projectile.BULLET, 2.5F, 0.6F, 0.85F, 2.0F, 28.0, 0, false, false, 47, "pistol", 0, 18.0F, 1500, 0, 25),
		new GunType("steel_pistol_45", "pis", "civ", "ceniza:ammo_45acp", 1, 8, 6.0F, 1, 350, 32.0, 2.4F, 1.32F, 34, GunType.ReloadKind.MAG, 1, GunType.Action.SEMI, GunType.Projectile.BULLET, 2.5F, 0.6F, 0.85F, 2.0F, 30.0, 0, false, false, 47, "pistol_heavy", 0, 15.0F, 1500, 0, 25),
		new GunType("revolver_357", "pis", "civ", "ceniza:ammo_357", 1, 6, 9.0F, 1, 200, 40.0, 2.4F, 1.32F, 56, GunType.ReloadKind.REVOLVER, 1, GunType.Action.REVOLVER, GunType.Projectile.BULLET, 2.4F, 0.45F, 0.85F, 2.0F, 34.0, 0, false, false, 33, "magnum", 0, 20.0F, 2000, 0, 25),
		new GunType("revolver_44", "pis", "civ", "ceniza:ammo_44", 1, 6, 11.0F, 1, 150, 45.0, 3.4F, 1.87F, 60, GunType.ReloadKind.REVOLVER, 1, GunType.Action.REVOLVER, GunType.Projectile.BULLET, 2.4F, 0.45F, 0.85F, 2.0F, 38.0, 0, false, false, 33, "magnum", 0, 19.0F, 2000, 0, 25),
		new GunType("heavy_pistol_50", "pis", "mil", "ceniza:ammo_50ae", 1, 7, 13.0F, 1, 180, 45.0, 4.8F, 2.64F, 40, GunType.ReloadKind.MAG, 1, GunType.Action.SEMI, GunType.Projectile.BULLET, 2.5F, 0.6F, 0.85F, 2.0F, 40.0, 0, false, false, 47, "magnum", 0, 18.0F, 1500, 0, 25),
		new GunType("machine_pistol", "pis", "mil", "ceniza:ammo_9mm", 1, 33, 4.5F, 1, 1100, 25.0, 2.4F, 1.32F, 36, GunType.ReloadKind.MAG, 3, GunType.Action.SEMI, GunType.Projectile.BULLET, 2.5F, 0.6F, 0.85F, 2.0F, 28.0, 0, false, false, 63, "pistol", 0, 18.0F, 2500, 0, 25),
		new GunType("flare_gun", "pis", "civ", "ceniza:flare", 1, 1, 4.0F, 1, 30, 60.0, 0.9F, 0.5F, 30, GunType.ReloadKind.SINGLE, 1, GunType.Action.SINGLE, GunType.Projectile.FLARE, 2.5F, 0.6F, 0.85F, 2.0F, 20.0, 0, false, false, 0, "flare", 0, 20.0F, 300, 0, 25),
		new GunType("smg_9mm", "smg", "mil", "ceniza:ammo_9mm", 1, 30, 5.0F, 1, 800, 40.0, 1.2F, 0.66F, 44, GunType.ReloadKind.MAG, 7, GunType.Action.SEMI, GunType.Projectile.BULLET, 3.0F, 0.9F, 0.8F, 2.0F, 26.0, 0, false, false, 63, "smg", 0, 18.0F, 2500, 0, 25),
		new GunType("compact_smg", "smg", "mil", "ceniza:ammo_9mm", 1, 32, 4.5F, 1, 600, 30.0, 1.2F, 0.66F, 40, GunType.ReloadKind.MAG, 2, GunType.Action.SEMI, GunType.Projectile.BULLET, 3.0F, 0.9F, 0.8F, 2.0F, 28.0, 0, false, false, 63, "smg", 0, 18.0F, 2500, 0, 25),
		new GunType("drum_smg_45", "smg", "mil", "ceniza:ammo_45acp", 1, 50, 6.0F, 1, 700, 35.0, 1.8F, 0.99F, 70, GunType.ReloadKind.MAG, 2, GunType.Action.SEMI, GunType.Projectile.BULLET, 3.0F, 0.9F, 0.8F, 2.0F, 30.0, 0, false, false, 63, "pistol_heavy", 0, 15.0F, 2500, 0, 25),
		new GunType("pdw_57", "smg", "mil", "ceniza:ammo_57", 1, 50, 5.0F, 1, 900, 45.0, 1.2F, 0.66F, 52, GunType.ReloadKind.MAG, 2, GunType.Action.SEMI, GunType.Projectile.BULLET, 3.0F, 0.9F, 0.8F, 2.0F, 26.0, 0, false, false, 63, "smg", 0, 22.0F, 2500, 0, 25),
		new GunType("pipe_smg", "smg", "imp", "ceniza:ammo_9mm", 1, 32, 4.5F, 1, 550, 25.0, 1.8F, 0.99F, 48, GunType.ReloadKind.MAG, 2, GunType.Action.SEMI, GunType.Projectile.BULLET, 4.800000000000001F, 1.9800000000000002F, 0.8F, 2.0F, 30.0, 0, false, false, 0, "smg", 0, 18.0F, 250, 0, 25),
		new GunType("pipe_shotgun", "esc", "imp", "ceniza:shell_12ga", 1, 1, 2.0F, 8, 30, 12.0, 5.78F, 2.31F, 44, GunType.ReloadKind.SINGLE, 1, GunType.Action.SINGLE, GunType.Projectile.BULLET, 7.0F, 5.5F, 0.85F, 1.5F, 36.0, 0, false, false, 0, "pipe", 0, 14.0F, 250, 0, 25),
		new GunType("sawed_off", "esc", "civ", "ceniza:shell_12ga", 1, 2, 2.5F, 9, 120, 10.0, 5.78F, 2.31F, 52, GunType.ReloadKind.BREAK, 1, GunType.Action.BREAK, GunType.Projectile.BULLET, 9.0F, 7.5F, 0.85F, 1.5F, 38.0, 0, false, false, 39, "shotgun", 0, 14.0F, 1200, 0, 25),
		new GunType("double_barrel", "esc", "civ", "ceniza:shell_12ga", 1, 2, 2.5F, 9, 120, 18.0, 4.08F, 1.63F, 52, GunType.ReloadKind.BREAK, 1, GunType.Action.BREAK, GunType.Projectile.BULLET, 6.0F, 4.5F, 0.85F, 1.5F, 38.0, 0, false, false, 39, "shotgun", 0, 14.0F, 1200, 0, 25),
		new GunType("pump_shotgun", "esc", "civ", "ceniza:shell_12ga", 1, 6, 2.5F, 9, 60, 20.0, 5.78F, 2.31F, 10, GunType.ReloadKind.SHELL, 1, GunType.Action.PUMP, GunType.Projectile.BULLET, 6.0F, 4.5F, 0.85F, 1.5F, 36.0, 0, false, false, 39, "shotgun", 0, 14.0F, 1200, 0, 25),
		new GunType("semi_shotgun", "esc", "mil", "ceniza:shell_12ga", 1, 7, 2.5F, 9, 200, 22.0, 5.78F, 2.31F, 9, GunType.ReloadKind.SHELL, 1, GunType.Action.SEMI, GunType.Projectile.BULLET, 6.0F, 4.5F, 0.85F, 1.5F, 36.0, 0, false, false, 63, "shotgun", 0, 14.0F, 1400, 0, 25),
		new GunType("lever_shotgun", "esc", "civ", "ceniza:shell_12ga", 1, 5, 2.5F, 9, 70, 20.0, 5.78F, 2.31F, 10, GunType.ReloadKind.SHELL, 1, GunType.Action.LEVER, GunType.Projectile.BULLET, 6.0F, 4.5F, 0.85F, 1.5F, 36.0, 0, false, false, 39, "shotgun", 0, 14.0F, 1200, 0, 25),
		new GunType("drum_shotgun", "esc", "mil", "ceniza:shell_12ga", 1, 20, 2.5F, 9, 300, 18.0, 4.08F, 1.63F, 70, GunType.ReloadKind.MAG, 3, GunType.Action.SEMI, GunType.Projectile.BULLET, 6.0F, 4.5F, 0.85F, 1.5F, 38.0, 0, false, false, 63, "shotgun", 0, 14.0F, 1400, 0, 25),
		new GunType("assault_rifle", "asa", "mil", "ceniza:ammo_762", 1, 30, 8.0F, 1, 600, 70.0, 2.4F, 0.96F, 50, GunType.ReloadKind.MAG, 3, GunType.Action.SEMI, GunType.Projectile.BULLET, 3.0F, 0.35F, 0.7F, 2.0F, 48.0, 0, false, false, 63, "rifle", 0, 26.0F, 2500, 0, 50),
		new GunType("carbine_556", "asa", "mil", "ceniza:ammo_556", 1, 30, 7.0F, 1, 750, 80.0, 1.6F, 0.64F, 46, GunType.ReloadKind.MAG, 3, GunType.Action.SEMI, GunType.Projectile.BULLET, 3.0F, 0.35F, 0.7F, 2.0F, 46.0, 0, false, false, 63, "rifle_light", 0, 30.0F, 2500, 0, 50),
		new GunType("bullpup_556", "asa", "mil", "ceniza:ammo_556", 1, 30, 7.0F, 1, 850, 80.0, 1.6F, 0.64F, 48, GunType.ReloadKind.MAG, 7, GunType.Action.SEMI, GunType.Projectile.BULLET, 3.0F, 0.35F, 0.7F, 2.0F, 46.0, 0, false, false, 62, "rifle_light", 2, 30.0F, 2500, 0, 50),
		new GunType("rifle_545", "asa", "mil", "ceniza:ammo_545", 1, 30, 7.0F, 1, 650, 75.0, 1.6F, 0.64F, 50, GunType.ReloadKind.MAG, 3, GunType.Action.SEMI, GunType.Projectile.BULLET, 3.0F, 0.35F, 0.7F, 2.0F, 46.0, 0, false, false, 63, "rifle_light", 0, 30.0F, 2500, 0, 50),
		new GunType("battle_rifle", "asa", "mil", "ceniza:ammo_762x51", 1, 20, 10.0F, 1, 600, 100.0, 3.4F, 1.36F, 56, GunType.ReloadKind.MAG, 3, GunType.Action.SEMI, GunType.Projectile.BULLET, 3.0F, 0.35F, 0.7F, 2.0F, 52.0, 0, false, false, 63, "rifle_heavy", 0, 32.0F, 2500, 0, 50),
		new GunType("lever_22", "car", "civ", "ceniza:ammo_22lr", 1, 15, 3.5F, 1, 120, 50.0, 0.9F, 0.36F, 6, GunType.ReloadKind.SHELL, 1, GunType.Action.LEVER, GunType.Projectile.BULLET, 2.6F, 0.25F, 0.65F, 2.0F, 14.0, 0, false, false, 55, "small", 0, 16.0F, 1600, 0, 50),
		new GunType("lever_3030", "car", "civ", "ceniza:ammo_3030", 1, 6, 10.0F, 1, 80, 90.0, 2.4F, 0.96F, 8, GunType.ReloadKind.SHELL, 1, GunType.Action.LEVER, GunType.Projectile.BULLET, 2.6F, 0.25F, 0.65F, 2.0F, 44.0, 0, false, false, 55, "rifle_heavy", 0, 24.0F, 1600, 0, 50),
		new GunType("semi_carbine", "car", "civ", "ceniza:ammo_762", 1, 10, 8.0F, 1, 300, 80.0, 2.4F, 0.96F, 40, GunType.ReloadKind.MAG, 1, GunType.Action.SEMI, GunType.Projectile.BULLET, 2.6F, 0.25F, 0.65F, 2.0F, 48.0, 0, false, false, 55, "rifle", 0, 26.0F, 1600, 0, 50),
		new GunType("dmr", "car", "mil", "ceniza:ammo_762x51", 1, 20, 11.0F, 1, 250, 120.0, 2.4F, 0.96F, 52, GunType.ReloadKind.MAG, 1, GunType.Action.SEMI, GunType.Projectile.BULLET, 2.6F, 0.25F, 0.65F, 2.0F, 52.0, 0, false, false, 62, "rifle_heavy", 4, 32.0F, 900, 0, 50),
		new GunType("hunting_rifle", "fra", "civ", "ceniza:ammo_762x51", 1, 5, 14.0F, 1, 45, 150.0, 3.4F, 1.36F, 60, GunType.ReloadKind.MAG, 1, GunType.Action.BOLT, GunType.Projectile.BULLET, 4.5F, 0.05F, 0.55F, 2.0F, 52.0, 0, false, false, 62, "rifle_heavy", 4, 32.0F, 900, 0, 100),
		new GunType("precision_338", "fra", "mil", "ceniza:ammo_338", 1, 5, 18.0F, 1, 40, 200.0, 4.8F, 1.92F, 64, GunType.ReloadKind.MAG, 1, GunType.Action.BOLT, GunType.Projectile.BULLET, 4.5F, 0.05F, 0.55F, 2.0F, 60.0, 0, false, false, 62, "sniper", 8, 36.0F, 900, 0, 100),
		new GunType("antimateriel_50", "fra", "mil", "ceniza:ammo_50bmg", 1, 10, 30.0F, 1, 90, 250.0, 4.8F, 1.92F, 80, GunType.ReloadKind.MAG, 1, GunType.Action.SEMI, GunType.Projectile.BULLET, 4.5F, 0.05F, 0.55F, 2.0F, 80.0, 0, true, false, 62, "fifty", 8, 40.0F, 900, 0, 100),
		new GunType("lmg_556", "ame", "mil", "ceniza:ammo_556", 1, 100, 7.0F, 1, 800, 80.0, 1.92F, 1.06F, 120, GunType.ReloadKind.MAG, 2, GunType.Action.SEMI, GunType.Projectile.BULLET, 4.5F, 1.2F, 0.75F, 2.0F, 46.0, 0, true, false, 35, "rifle_light", 0, 30.0F, 4000, 0, 50),
		new GunType("gpmg_762", "ame", "mil", "ceniza:ammo_762x51", 1, 100, 10.0F, 1, 600, 100.0, 2.72F, 1.5F, 140, GunType.ReloadKind.MAG, 2, GunType.Action.SEMI, GunType.Projectile.BULLET, 4.5F, 1.2F, 0.75F, 2.0F, 52.0, 0, true, false, 35, "rifle_heavy", 0, 32.0F, 4000, 0, 50),
		new GunType("hmg_50", "ame", "esp", "ceniza:ammo_50bmg", 1, 100, 28.0F, 1, 500, 150.0, 1.28F, 0.7F, 160, GunType.ReloadKind.MAG, 2, GunType.Action.SEMI, GunType.Projectile.BULLET, 4.5F, 1.2F, 0.75F, 2.0F, 80.0, 0, true, true, 35, "fifty", 0, 40.0F, 4000, 0, 50),
		new GunType("minigun", "ame", "esp", "ceniza:ammo_762x51", 1, 500, 9.0F, 1, 2400, 80.0, 1.28F, 0.7F, 200, GunType.ReloadKind.MAG, 2, GunType.Action.SEMI, GunType.Projectile.BULLET, 4.5F, 1.2F, 0.75F, 2.0F, 64.0, 16, true, false, 0, "minigun", 0, 32.0F, 9000, 0, 50),
		new GunType("repeating_crossbow", "lan", "imp", "ceniza:crossbow_bolt", 1, 5, 8.0F, 1, 60, 50.0, 0.36F, 0.14F, 50, GunType.ReloadKind.MAG, 1, GunType.Action.LEVER, GunType.Projectile.BOLT, 2.5F, 0.8F, 0.8F, 2.0F, 4.0, 0, false, false, 0, "crossbow", 0, 20.0F, 700, 22, 25),
		new GunType("compound_bow", "lan", "civ", "minecraft:arrow", 1, 1, 9.0F, 1, 40, 60.0, 0.36F, 0.14F, 16, GunType.ReloadKind.SINGLE, 1, GunType.Action.SINGLE, GunType.Projectile.ARROW, 2.5F, 0.8F, 0.8F, 2.0F, 3.0, 0, false, false, 0, "bow", 0, 20.0F, 800, 16, 25),
		new GunType("grenade_launcher", "lan", "mil", "ceniza:grenade_40mm", 1, 1, 20.0F, 1, 20, 60.0, 3.4F, 1.36F, 50, GunType.ReloadKind.BREAK, 1, GunType.Action.BREAK, GunType.Projectile.GRENADE, 2.5F, 0.8F, 0.8F, 1.0F, 64.0, 0, false, false, 0, "launcher", 0, 20.0F, 400, 0, 25),
		new GunType("drum_grenade_launcher", "lan", "mil", "ceniza:grenade_40mm", 1, 6, 20.0F, 1, 60, 60.0, 3.4F, 1.36F, 120, GunType.ReloadKind.REVOLVER, 1, GunType.Action.REVOLVER, GunType.Projectile.GRENADE, 2.4F, 0.45F, 0.8F, 1.0F, 64.0, 0, false, false, 0, "launcher", 0, 20.0F, 500, 0, 25),
		new GunType("rocket_launcher", "lan", "mil", "ceniza:rocket", 1, 1, 35.0F, 1, 10, 100.0, 4.8F, 1.92F, 80, GunType.ReloadKind.SINGLE, 1, GunType.Action.SINGLE, GunType.Projectile.ROCKET, 2.5F, 0.8F, 0.8F, 1.0F, 80.0, 0, true, false, 0, "rocket", 2, 20.0F, 120, 0, 25),
		new GunType("flamethrower", "lan", "esp", "ceniza:fuel_canister", 100, 100, 2.0F, 1, 1200, 8.0, 0.9F, 0.36F, 80, GunType.ReloadKind.MAG, 2, GunType.Action.SEMI, GunType.Projectile.FLAME, 2.5F, 0.8F, 0.8F, 1.0F, 30.0, 0, true, false, 0, "flame", 0, 20.0F, 3000, 0, 25),
		new GunType("harpoon_gun", "lan", "civ", "ceniza:harpoon", 1, 1, 10.0F, 1, 30, 25.0, 0.64F, 0.26F, 40, GunType.ReloadKind.SINGLE, 1, GunType.Action.SINGLE, GunType.Projectile.HARPOON, 2.5F, 0.8F, 0.8F, 2.0F, 6.0, 0, false, false, 0, "harpoon", 0, 20.0F, 500, 0, 25)
	);

	public static final List<AmmoDef> AMMO = List.of(
		new AmmoDef("ammo_22lr", ".22 LR", 3.0F, 1, 64),
		new AmmoDef("ammo_9mm", "9 mm", 5.0F, 1, 64),
		new AmmoDef("ammo_45acp", ".45 ACP", 6.0F, 1, 64),
		new AmmoDef("ammo_57", "5.7×28 mm", 5.0F, 1, 64),
		new AmmoDef("ammo_357", ".357 Magnum", 9.0F, 1, 64),
		new AmmoDef("ammo_44", ".44 Magnum", 11.0F, 1, 64),
		new AmmoDef("ammo_50ae", ".50 AE", 13.0F, 1, 64),
		new AmmoDef("ammo_556", "5.56×45 mm", 7.0F, 1, 64),
		new AmmoDef("ammo_545", "5.45×39 mm", 7.0F, 1, 64),
		new AmmoDef("ammo_762", "7.62×39 mm", 8.0F, 1, 64),
		new AmmoDef("ammo_3030", ".30-30", 10.0F, 1, 64),
		new AmmoDef("ammo_762x51", "7.62×51 mm", 10.0F, 1, 64),
		new AmmoDef("ammo_338", ".338", 18.0F, 1, 32),
		new AmmoDef("ammo_50bmg", ".50 BMG", 30.0F, 1, 32),
		new AmmoDef("shell_12ga", "Calibre 12", 2.5F, 9, 32),
		new AmmoDef("grenade_40mm", "Granada 40 mm", 20.0F, 1, 16),
		new AmmoDef("rocket", "Cohete", 35.0F, 1, 8),
		new AmmoDef("fuel_canister", "Combustible", 2.0F, 1, 8),
		new AmmoDef("nails", "Clavos", 3.0F, 1, 64),
		new AmmoDef("crossbow_bolt", "Virote", 8.0F, 1, 64),
		new AmmoDef("flare", "Bengala", 4.0F, 1, 16),
		new AmmoDef("harpoon", "Arpón", 10.0F, 1, 16)
	);

	public static final List<String> PARTS = List.of("pistol_frame", "revolver_frame", "smg_receiver", "shotgun_receiver", "rifle_receiver", "heavy_receiver", "short_barrel", "medium_barrel", "long_barrel", "shotgun_barrel", "heavy_barrel", "firing_mechanism", "fire_selector", "bolt", "slide", "spring", "cylinder", "wood_stock", "polymer_stock", "handguard", "magazine", "ammo_box", "iron_pipe", "simple_mechanism", "casing", "primer", "refined_powder");

	public static final List<AttachmentType> ATTACHMENTS = List.of(
		new AttachmentType("red_dot", 1, 0.85F, 0.8F, 1.0F, 1.15F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of(), "Punto rojo sin aumento: apuntas más rápido y más preciso. N cambia la retícula.", "reflex", 1, 0),
		new AttachmentType("holo_sight", 1, 0.8F, 0.75F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of(), "Anillo de 65 MOA con punto central, rápida a corta y media distancia.", "holo", 1, 0),
		new AttachmentType("acog_4x", 1, 0.3F, 0.5F, 1.0F, 0.9F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, true, false, false, Set.of("smg", "asa", "car", "fra", "ame"), "Prismática compacta con retícula iluminada y marcas de caída.", "acog", 4, 0),
		new AttachmentType("scope_4x", 1, 0.3F, 0.45F, 1.0F, 0.8F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, true, false, false, Set.of("asa", "car", "fra", "ame"), "Aumento 4x con visor a pantalla completa. N cambia la retícula.", "scope", 4, 0),
		new AttachmentType("scope_8x", 1, 0.14F, 0.3F, 1.0F, 0.7F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, true, false, false, Set.of("car", "fra"), "Aumento 8x para tiro lejano, retícula mil-dot.", "scope", 8, 0),
		new AttachmentType("nv_scope", 1, 0.3F, 0.5F, 1.0F, 0.8F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, true, false, false, Set.of("smg", "asa", "car", "fra", "ame"), "Intensificador de luz: ves de noche y en cuevas. Mayús+N cambia fósforo verde o blanco.", "nv", 4, 0),
		new AttachmentType("thermal_scope", 1, 0.4F, 0.55F, 1.0F, 0.8F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, true, false, false, Set.of("smg", "asa", "car", "fra", "ame"), "Detecta el calor: los cuerpos brillan aunque estén a oscuras. Mayús+N cambia la paleta.", "thermal", 3, 0),
		new AttachmentType("suppressor", 2, 9.0F, 1.0F, 1.0F, 1.0F, 0.92F, 1.0F, 0.35F, 0.95F, 0.9F, 1.0F, 1.0F, 1.0F, false, true, false, Set.of("pis", "smg", "asa", "car", "fra"), "Ruido -65 %: atrae a muchos menos zombis.", "", 0, 0),
		new AttachmentType("compensator", 2, 9.0F, 1.0F, 1.0F, 1.0F, 0.72F, 1.0F, 1.1F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of("pis", "smg", "asa", "car", "fra", "ame"), "Reduce mucho la subida del cañón.", "", 0, 0),
		new AttachmentType("flash_hider", 2, 9.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.7F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, true, Set.of("smg", "asa", "car", "fra", "ame"), "Menos fogonazo y menos retroceso lateral.", "", 0, 0),
		new AttachmentType("choke", 2, 9.0F, 0.6F, 0.6F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of("esc"), "Concentra los perdigones: más alcance útil.", "", 0, 0),
		new AttachmentType("vertical_grip", 4, 9.0F, 1.0F, 1.0F, 1.0F, 0.8F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of("smg", "asa", "esc", "ame"), "Controla la subida en ráfaga.", "", 0, 0),
		new AttachmentType("angled_grip", 4, 9.0F, 1.0F, 1.0F, 1.35F, 1.0F, 0.72F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of("smg", "asa", "car"), "Apuntas más rápido y oscila menos.", "", 0, 0),
		new AttachmentType("bipod", 4, 9.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.45F, false, false, false, Set.of("asa", "car", "fra", "ame"), "Agachado: retroceso -55 %.", "", 0, 0),
		new AttachmentType("laser", 32, 9.0F, 1.0F, 0.6F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of(), "Puntero rojo visible: marca dónde van tus balas desde la cadera. Dispersión -40 %.", "", 0, 1),
		new AttachmentType("laser_green", 32, 9.0F, 1.0F, 0.55F, 1.05F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of(), "Verde, más visible de día y a más distancia. Dispersión -45 %.", "", 0, 2),
		new AttachmentType("peq_ir", 32, 9.0F, 1.0F, 0.5F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of(), "Láser infrarrojo: invisible a simple vista, solo se ve con visión nocturna. Ideal para no delatarte.", "", 0, 3),
		new AttachmentType("extended_mag", 8, 9.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.5F, 1.1F, 1.0F, false, false, false, Set.of(), "+50 % de balas por cargador.", "", 0, 0),
		new AttachmentType("drum_mag", 8, 9.0F, 1.0F, 1.0F, 0.85F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 2.0F, 1.4F, 1.0F, false, false, false, Set.of("smg", "asa"), "Doble capacidad, recarga lenta.", "", 0, 0),
		new AttachmentType("fast_mag", 8, 9.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.68F, 1.0F, false, false, false, Set.of(), "Recargas un 32 % más rápido.", "", 0, 0),
		new AttachmentType("padded_stock", 16, 9.0F, 1.0F, 1.0F, 1.0F, 0.85F, 0.85F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of(), "Retroceso general -15 %.", "", 0, 0),
		new AttachmentType("tactical_stock", 16, 9.0F, 1.0F, 0.85F, 1.2F, 0.9F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, false, false, false, Set.of(), "Más estable y rápida al apuntar.", "", 0, 0)
	);

	private static final Map<String, AttachmentType> ATTACHMENT_BY_ID = new HashMap<>();

	static {
		for (AttachmentType a : ATTACHMENTS) {
			ATTACHMENT_BY_ID.put(a.id(), a);
		}
	}

	private GunCatalog() {
	}

	public static AttachmentType attachment(String id) {
		return ATTACHMENT_BY_ID.get(id);
	}
}
