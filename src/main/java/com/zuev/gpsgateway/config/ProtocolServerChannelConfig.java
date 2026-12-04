package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.channelinitializer.base.ProtocolChannelInitializer;

public record ProtocolServerChannelConfig(String protocolName,
                                          int port,
                                          ProtocolChannelInitializer childChannelInitializer) {
}
