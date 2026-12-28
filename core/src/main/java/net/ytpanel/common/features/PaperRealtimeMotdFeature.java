package net.ytpanel.common.features;

import java.util.concurrent.CompletableFuture;

public interface PaperRealtimeMotdFeature {
    CompletableFuture<String> getMotdAsync();
}
