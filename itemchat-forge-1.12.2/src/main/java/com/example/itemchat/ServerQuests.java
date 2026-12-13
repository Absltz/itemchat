package com.example.itemchat;

import com.feed_the_beast.ftbquests.quest.ServerQuestFile;

final class ServerQuests {
    static boolean exists(int id) {
        ServerQuestFile file = ServerQuestFile.INSTANCE;
        return file != null && file.getQuest(id) != null;
    }
}
