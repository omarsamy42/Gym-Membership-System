package model;

import java.util.EnumSet;
import java.util.Set;

public enum Role {
    ADMIN(EnumSet.allOf(Feature.class)),
    STAFF(EnumSet.of(Feature.MEMBERS, Feature.MEMBERSHIPS, Feature.SESSIONS, Feature.PROFILE)),
    TRAINER(EnumSet.of(Feature.SESSIONS, Feature.PROFILE));

    private final Set<Feature> allowed;

    Role(Set<Feature> allowed) { this.allowed = allowed; }

    public boolean canAccess(Feature f) { return allowed.contains(f); }
}
