package com.sunsheen.mom.devops.listener;

public interface BuildConsoleStreamListener {

    void onData(String newLogChunk);

    void finished();
}
