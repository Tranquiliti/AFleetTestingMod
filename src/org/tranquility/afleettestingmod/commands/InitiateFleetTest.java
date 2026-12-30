package org.tranquility.afleettestingmod.commands;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.FleetDataAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.SpecialItemData;
import com.fs.starfarer.api.characters.OfficerDataAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.DModManager;
import com.fs.starfarer.api.impl.campaign.ids.HullMods;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.ids.Items;
import com.fs.starfarer.api.loading.VariantSource;
import com.fs.starfarer.api.util.Misc;
import org.lazywizard.console.BaseCommand;
import org.lazywizard.console.CommonStrings;
import org.lazywizard.console.Console;
import org.lazywizard.console.commands.*;

public class InitiateFleetTest implements BaseCommand {
    @Override
    public CommandResult runCommand(String args, CommandContext context) {
        Global.getSector().getMemoryWithoutUpdate().set("$afleettestingmod_InitiateFleetTest", true);
        if (!context.isInCampaign()) {
            Console.showMessage(CommonStrings.ERROR_CAMPAIGN_ONLY);
            return CommandResult.WRONG_CONTEXT;
        }

        SectorEntityToken storage = Storage.getStorageEntity();
        if (storage == null) {
            Console.showMessage("Error: Storage has not been set!");
            return CommandResult.ERROR;
        }

        if (args.equalsIgnoreCase("clear")) {
            // Sets player flagship to a special Kite (LP) variant
            FleetMemberAPI flagship = Global.getFactory().createFleetMember(FleetMemberType.SHIP, "kite_luddic_path_Hull");
            ShipVariantAPI variant = flagship.getVariant().clone();
            DModManager.setDHull(variant);
            variant.setSource(VariantSource.REFIT);
            flagship.setVariant(variant, false, true);
            variant.setVariantDisplayName("Raider");
            variant.setNumFluxCapacitors(3);

            // S-mods
            variant.addPermaMod(HullMods.AUGMENTEDENGINES, true);
            variant.addPermaMod(HullMods.INSULATEDENGINE, true);
            variant.addPermaMod(HullMods.SOLAR_SHIELDING, true);
            // D-mods
            variant.addPermaMod(HullMods.COMP_ARMOR, false);
            variant.addPermaMod(HullMods.DAMAGED_MOUNTS, false);
            variant.addPermaMod(HullMods.DEGRADED_SHIELDS, false);
            variant.addPermaMod(HullMods.COMP_STRUCTURE, false);
            variant.addPermaMod(HullMods.FRAGILE_SUBSYSTEMS, false);
            // Hullmods
            variant.addMod(HullMods.EFFICIENCY_OVERHAUL);
            variant.addMod(HullMods.HIRESSENSORS);
            variant.addMod(HullMods.NAV_RELAY);
            variant.addMod(HullMods.UNSTABLE_INJECTOR);

            FleetDataAPI player = Global.getSector().getPlayerFleet().getFleetData();
            player.addFleetMember(flagship);
            player.setFlagship(flagship);

            // Removes all officers from player fleet
            for (OfficerDataAPI officer : player.getOfficersCopy())
                player.removeOfficer(officer.getPerson());

            // Remove all ships beside the flagship
            for (FleetMemberAPI member : player.getMembersListCopy())
                if (!member.isFlagship()) player.removeFleetMember(member);

            // Clear player inventory
            Global.getSector().getPlayerFleet().getCargo().clear();

            new AddSupplies().runCommand("", context);
            new AddCrew().runCommand("", context);
            new AddFuel().runCommand("", context);
            new Repair().runCommand("", context);
        }

        if (storage.getMarket() != null) {
            // Enables repairing at dockyard and changing logistics hullmods
            storage.getMarket().addIndustry(Industries.SPACEPORT);

            // Enables changing s-mods
            storage.getMarket().addIndustry(Industries.HEAVYINDUSTRY);
            storage.getMarket().setPlayerOwned(true);

            // Allow use of abandoned station storage in Survival mode
            if (Misc.isExtended()) storage.getMemoryWithoutUpdate().unset("$abandonedStation");
        }
        new AddCredits().runCommand("999968000", context);
        new AddXP().runCommand("11710000", context); // Enough to go from level 1 to 15
        new AddStoryPoints().runCommand("9999944", context);
        new Jump().runCommand(storage.getContainingLocation().getId(), context);
        new GoTo().runCommand(storage.getId(), context);
        new AllBlueprints().runCommand("", context);
        new AllCommodities().runCommand("", context);
        new AllHullmods().runCommand("", context);
        new AllHulls().runCommand("", context);
        new AllWeapons().runCommand("", context);
        new AllWings().runCommand("", context);
        CargoAPI cargo = Storage.retrieveStorage();
        cargo.addSpecial(new SpecialItemData(Items.FRAGMENT_FABRICATOR, null), 10000);
        cargo.addSpecial(new SpecialItemData(Items.THREAT_PROCESSING_UNIT, null), 10000);
        cargo.addSpecial(new SpecialItemData(Items.SHROUDED_THUNDERHEAD, null), 10000);
        cargo.addSpecial(new SpecialItemData(Items.SHROUDED_MANTLE, null), 10000);
        cargo.addSpecial(new SpecialItemData(Items.SHROUDED_LENS, null), 10000);
        cargo.sort();

        Console.showMessage("Player fleet configured for fleet testing.");
        return CommandResult.SUCCESS;
    }
}