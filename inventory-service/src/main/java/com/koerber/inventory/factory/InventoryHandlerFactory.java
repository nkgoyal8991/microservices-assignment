package com.koerber.inventory.factory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory for creating InventoryHandler instances.
 * Automatically discovers all InventoryHandler beans registered in the Spring context.
 * To add a new strategy, simply create a new class implementing InventoryHandler
 * and annotate it with @Component.
 */
@Component
@Slf4j
public class InventoryHandlerFactory {

    private final Map<String, InventoryHandler> handlers;

    public InventoryHandlerFactory(List<InventoryHandler> handlerList) {
        this.handlers = handlerList.stream()
                .collect(Collectors.toMap(InventoryHandler::getType, Function.identity()));
        log.info("Initialized InventoryHandlerFactory with {} handlers: {}", 
                handlers.size(), handlers.keySet());
    }

    /**
     * Returns the handler for the given type, or the default FEFO handler if type is unknown.
     */
    public InventoryHandler getHandler(String type) {
        log.debug("Fetching inventory handler for type: {}", type);
        InventoryHandler handler = handlers.get(type);
        if (handler == null) {
            log.warn("Handler not found for type: {}. Using default FEFO handler", type);
            return handlers.get("FEFO");
        }
        log.debug("Using handler: {} for type: {}", handler.getClass().getSimpleName(), type);
        return handler;
    }

    /**
     * Returns the default inventory handler (FEFO).
     */
    public InventoryHandler getDefaultHandler() {
        log.debug("Using default FEFO handler");
        return getHandler("FEFO");
    }
}
