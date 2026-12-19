package com.epam.medwarehouse.entity.criteria;

import com.epam.medwarehouse.entity.AdministrationRoute;
import com.epam.medwarehouse.entity.Injection;

import java.util.Objects;

/** Matches injections administered by the given route. */
public record RouteParameter(AdministrationRoute route) implements Parameter<Injection> {

    public RouteParameter {
        Objects.requireNonNull(route, "route");
    }

    @Override
    public boolean test(Injection injection) {
        return injection != null && injection.getRoute() == route;
    }
}
