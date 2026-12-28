package org.example.commands;

import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class AnglerCommand extends AbstractCommandCollection {

    public AnglerCommand(){

        super("angler","Extreme Angling debug commands");
        addSubCommand(new ForceCatchCommand());
        addSubCommand(new ListFishCommand());
    }

}
