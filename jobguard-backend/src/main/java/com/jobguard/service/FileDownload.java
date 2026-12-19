package com.jobguard.service;

import org.springframework.core.io.Resource;

public record FileDownload(Resource resource, String filename) {}
