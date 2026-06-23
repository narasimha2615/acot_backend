package com.narasimha.ai.orchestrator.validation;

import com.narasimha.ai.orchestrator.model.Intent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry that auto-wires all {@link IntentDefinition} beans and resolves
 * the correct definition for a given intent at runtime.
 * <p>
 * Adding support for a new intent only requires creating a new {@link IntentDefinition}
 * Spring component — no changes to this registry are needed.
 */
@Component
public class IntentDefinitionRegistry {

    private static final Logger log = LoggerFactory.getLogger(IntentDefinitionRegistry.class);

    private final Map<Intent, IntentDefinition> definitionMap;
    private final IntentDefinition fallbackDefinition;

    /**
     * Constructs the registry by scanning all available {@link IntentDefinition} beans
     * and building a lookup map keyed by supported intent.
     *
     * @param definitions all available intent definition beans
     */
    public IntentDefinitionRegistry(List<IntentDefinition> definitions) {
        this.definitionMap = new HashMap<>();
        IntentDefinition noReqDef = null;

        for (IntentDefinition definition : definitions) {
            for (Intent intent : definition.getSupportedIntents()) {
                if (definitionMap.containsKey(intent)) {
                    log.warn("Multiple IntentDefinitions registered for intent: {}. Last one wins.", intent);
                }
                definitionMap.put(intent, definition);
            }
            // Keep reference to the NoRequirements catch-all definition
            if (definition.getSupportedIntents().contains(Intent.UNKNOWN)) {
                noReqDef = definition;
            }
        }

        this.fallbackDefinition = noReqDef;
        log.info("IntentDefinitionRegistry initialized with {} intent mappings across {} definitions.",
                definitionMap.size(), definitions.size());
    }

    /**
     * Resolves the {@link IntentDefinition} for the given intent.
     * Falls back to the no-requirements definition (always execute) if no specific definition exists.
     *
     * @param intent the resolved intent
     * @return the matching definition, or the fallback catch-all
     */
    public IntentDefinition resolve(Intent intent) {
        IntentDefinition resolved = definitionMap.get(intent);
        if (resolved == null) {
            log.debug("No IntentDefinition found for intent: {}. Using no-requirements fallback.", intent);
            return fallbackDefinition;
        }
        return resolved;
    }
}
