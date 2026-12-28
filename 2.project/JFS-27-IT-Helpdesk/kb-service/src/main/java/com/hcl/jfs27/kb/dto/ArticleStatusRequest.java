package com.hcl.jfs27.kb.dto;

import com.hcl.jfs27.kb.ArticleStatus;
import jakarta.validation.constraints.NotNull;

public record ArticleStatusRequest(@NotNull ArticleStatus status) {
}
