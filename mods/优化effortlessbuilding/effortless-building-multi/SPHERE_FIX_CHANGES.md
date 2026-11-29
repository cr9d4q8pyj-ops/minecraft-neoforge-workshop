# Sphere geometry modification — 4.2-spherefix.1

Upstream: https://github.com/Requios/effortless-building-multi
Base commit: 5e38603322cf30b120283a06e796b36dc43c1509

Modified 2026-11-24: replace the nested 2D ellipse-radius calculation in shared
Sphere.java with the ray intersection of a three-dimensional ellipsoid. This
corrects direction-dependent omissions when horizontal and vertical radii differ.
Center points and collapsed axes are handled without division by zero.

The existing public method signature and solid/hollow sampling callers are used.
The project version identifies this local modification as 4.2-spherefix.1.
This modification is licensed under LGPL-3.0-only, like the upstream project.

See the adjacent patch project and tests in the complete source bundle for the
NeoForge-only binary rebuild and geometry regression checks.
