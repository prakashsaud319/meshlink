package org.meshlink.app;

interface Transport {
    interface Events {
        void found(String endpoint, String alias);
        void lost(String endpoint);
        void approval(String endpoint, String alias, String code);
        void connected(String endpoint);
        void disconnected(String endpoint);
        void bytes(String endpoint, byte[] bytes);
        void problem();
        void started();
    }
    void start(String alias);
    void stop();
    void request(String endpoint, String alias);
    void approve(String endpoint, boolean accept);
    void send(String endpoint, byte[] bytes, Runnable failed);
    void disconnect(String endpoint);
}
