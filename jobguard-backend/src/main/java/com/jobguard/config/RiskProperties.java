package com.jobguard.config;

import com.jobguard.util.RiskWeights;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Binds jobguard.risk.* from application.properties onto the weights used by the risk engine. */
@Component
@ConfigurationProperties(prefix = "jobguard.risk")
public class RiskProperties extends RiskWeights {
}
