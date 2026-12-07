package sk.inferencia.repository;

import java.util.List;

public record ZostavenyDotaz(String sql, List<Object> parametre) {
}