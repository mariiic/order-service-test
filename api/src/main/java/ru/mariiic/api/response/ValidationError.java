package ru.mariiic.api.response;

import java.util.List;

public record ValidationError(List<Violation>  violations) {
}
