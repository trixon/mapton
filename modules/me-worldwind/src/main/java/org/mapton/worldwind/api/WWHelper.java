/*
 * Copyright 2023 Patrik Karlström.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.mapton.worldwind.api;

import gov.nasa.worldwind.geom.Angle;
import gov.nasa.worldwind.geom.LatLon;
import gov.nasa.worldwind.geom.Position;
import gov.nasa.worldwind.geom.Sector;
import gov.nasa.worldwind.layers.Layer;
import gov.nasa.worldwind.render.BasicShapeAttributes;
import gov.nasa.worldwind.render.Material;
import gov.nasa.worldwind.render.Offset;
import gov.nasa.worldwind.render.Path;
import gov.nasa.worldwind.render.PointPlacemarkAttributes;
import gov.nasa.worldwind.render.Renderable;
import java.util.ArrayList;
import java.util.Arrays;
import org.apache.commons.lang3.StringUtils;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.mapton.api.MLatLon;
import org.mapton.api.MLatLonBox;
import org.mapton.api.MPoiStyle.ImageLocation;
import org.mapton.worldwind.LayerObjectView;
import org.openide.util.NbPreferences;
import se.trixon.almond.swingfx.SwingFxHelper;

/**
 *
 * @author Patrik Karlström
 */
public class WWHelper {

    public static final String KEY_FAST_OPEN = "mapton.layer.fast_open";
    public static final String KEY_HOOVER_TEXT = "mapton.hoover.text";
    public static final String KEY_LAYER_CATEGORY = "mapton.layer.category";
    public static final String KEY_LAYER_HIDE_FROM_MANAGER = "mapton.layer.hide_from_manager";
    public static final String KEY_MAP_OBJECT = "mapton.map_objekt";
    public static final String KEY_RUNNABLE_HOOVER_OFF = "mapton.runnable.hoover_off";
    public static final String KEY_RUNNABLE_HOOVER_ON = "mapton.runnable.hoover";
    public static final String KEY_RUNNABLE_LEFT_CLICK = "mapton.runnable.left_click";
    public static final String KEY_RUNNABLE_LEFT_DOUBLE_CLICK = "mapton.runnable.left_double_click";
    private static final BasicShapeAttributes INDICATOR_CIRCLE_ATTRIBUTES = new BasicShapeAttributes();
    private static final BasicShapeAttributes INDICATOR_POLE_ATTRIBUTES = new BasicShapeAttributes();

    static {
        INDICATOR_CIRCLE_ATTRIBUTES.setDrawInterior(false);
        INDICATOR_CIRCLE_ATTRIBUTES.setOutlineMaterial(Material.RED);
        INDICATOR_CIRCLE_ATTRIBUTES.setOutlineWidth(2.0);

        INDICATOR_POLE_ATTRIBUTES.setDrawInterior(false);
        INDICATOR_POLE_ATTRIBUTES.setDrawOutline(true);
        INDICATOR_POLE_ATTRIBUTES.setOutlineMaterial(Material.WHITE);
        INDICATOR_POLE_ATTRIBUTES.setOutlineOpacity(0.5);
        INDICATOR_POLE_ATTRIBUTES.setOutlineWidth(2.0);
    }

    public static PointPlacemarkAttributes createHighlightAttributes(PointPlacemarkAttributes attrs, double scale) {
        var highlightAttrs = new PointPlacemarkAttributes(attrs);
        if (attrs.getScale() != null) {
            highlightAttrs.setScale(attrs.getScale() * scale);
        }

        if (attrs.getLabelScale() != null) {
            highlightAttrs.setLabelScale(attrs.getLabelScale() * scale);
        }

        return highlightAttrs;
    }

    public static Renderable createIndicator(MLatLon latLon) {
        return createIndicator(latLon, 2.0);
    }

    public static Renderable createIndicator(MLatLon latLon, double radius) {
        var centerPosition = positionFromLatLon(latLon);
        var nodes = createNodes(centerPosition, radius, 16);
        var pathPositions = new ArrayList<Position>();
        for (var node : nodes) {
            pathPositions.add(new Position(node.getLatitude(), node.getLongitude(), 0.1));
        }
        pathPositions.add(pathPositions.get(0));
        var circlePath = new Path(pathPositions);
        circlePath.setAttributes(INDICATOR_CIRCLE_ATTRIBUTES);

        return circlePath;
    }

    public static Renderable createIndicatorPole(MLatLon latLon) {
        var path = new Path(WWHelper.positionFromLatLon(latLon, 0), WWHelper.positionFromLatLon(latLon, 100));
        path.setAttributes(INDICATOR_POLE_ATTRIBUTES);

        return path;
    }

    public static Material createMaterial(javafx.scene.paint.Color color) {
        return new Material(SwingFxHelper.colorToAwtColor(color));
    }

    public static ArrayList<LatLon> createNodes(Position position, double radius, int nodes, double offsetAzimuth) {
        if (nodes < 3) {
            throw new IllegalArgumentException();
        }

        var list = new ArrayList<LatLon>();

        for (int i = 0; i < nodes; i++) {
            list.add(movePolar(position, offsetAzimuth + i * 360.0 / nodes, radius));
        }

        return list;
    }

    public static ArrayList<LatLon> createNodes(Position position, double radius, int nodes) {
        return createNodes(position, radius, nodes, 0);
    }

    public static String getCategory(Layer layer) {
        return StringUtils.defaultString((String) layer.getValue(WWHelper.KEY_LAYER_CATEGORY));
    }

    public static String getLayerPath(Layer layer) {
        return "%s/%s".formatted(getCategory(layer), layer.getName());
    }

    public static boolean isStoredAsVisible(Layer layer, boolean defaultEnablement) {
        var visibilityPreferences = NbPreferences.forModule(LayerObjectView.class).node("layer_visibility");

        return visibilityPreferences.getBoolean(WWHelper.getLayerPath(layer), layer.isEnabled());
    }

    public static MLatLon latLonFromPosition(Position position) {
        return new MLatLon(
                position.getLatitude().getDegrees(),
                position.getLongitude().getDegrees()
        );
    }

    public static Position movePolar(Position position, double bearing, double distance) {
        var latLon = latLonFromPosition(position).getDestinationPoint(bearing, distance);

        return Position.fromDegrees(latLon.getLatitude(), latLon.getLongitude());
    }

    public static Position movePolar(Position position, double bearing, double distance, double elevation) {
        var latLon = latLonFromPosition(position).getDestinationPoint(bearing, distance);

        return Position.fromDegrees(latLon.getLatitude(), latLon.getLongitude(), elevation);
    }

    public static Offset offsetFromImageLocation(ImageLocation imageLocation) {
        switch (imageLocation) {
            case BOTTOM_LEFT:
                return Offset.fromFraction(0.0, 0.0);
            case BOTTOM_CENTER:
                return Offset.fromFraction(0.5, 0.0);
            case BOTTOM_RIGHT:
                return Offset.fromFraction(1.0, 0.0);
            case MIDDLE_LEFT:
                return Offset.fromFraction(0.0, 0.5);
            case MIDDLE_CENTER:
                return Offset.fromFraction(0.5, 0.5);
            case MIDDLE_RIGHT:
                return Offset.fromFraction(1.0, 0.5);
            case TOP_LEFT:
                return Offset.fromFraction(0.0, 1.0);
            case TOP_CENTER:
                return Offset.fromFraction(0.5, 1.0);
            case TOP_RIGHT:
                return Offset.fromFraction(1.0, 1.0);
            default:
                throw new AssertionError();
        }
    }

    public static Position positionFromLatLon(MLatLon latLon) {
        return Position.fromDegrees(latLon.getLatitude(), latLon.getLongitude());
    }

    public static Position positionFromLatLon(MLatLon latLon, double elevation) {
        return Position.fromDegrees(latLon.getLatitude(), latLon.getLongitude(), elevation);
    }

    public static Position positionFromPosition(Position position, double elevation) {
        return Position.fromDegrees(position.getLatitude().degrees, position.getLongitude().degrees, elevation);
    }

    public static ArrayList<Position> positionsFromGeometry(Geometry geometry, double elevation) {
        var positions = new ArrayList<Position>();

        for (var coordinate : geometry.getCoordinates()) {
            positions.add(Position.fromDegrees(coordinate.y, coordinate.x, elevation));
        }

        return positions;
    }

    public static Sector sectorFromCoordinates(ArrayList<Coordinate> coordinates) {
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = Double.MIN_VALUE;
        double maxY = Double.MIN_VALUE;

        for (var coordinate : coordinates) {
            minX = Math.min(minX, coordinate.x);
            minY = Math.min(minY, coordinate.y);
            maxX = Math.max(maxX, coordinate.x);
            maxY = Math.max(maxY, coordinate.y);
        }

        var sector = new Sector(
                Angle.fromDegreesLatitude(minY),
                Angle.fromDegreesLatitude(maxY),
                Angle.fromDegreesLongitude(minX),
                Angle.fromDegreesLongitude(maxX)
        );

        return sector;
    }

    public static Sector sectorFromGeometry(Geometry geometry) {
        return sectorFromCoordinates(new ArrayList<Coordinate>(Arrays.asList(geometry.getCoordinates())));
    }

    public static Sector sectorFromLatLonBox(MLatLonBox latLonBox) {
        return new Sector(
                Angle.fromDegreesLatitude(latLonBox.getSouthWest().getLatitude()),
                Angle.fromDegreesLatitude(latLonBox.getNorthEast().getLatitude()),
                Angle.fromDegreesLongitude(latLonBox.getSouthWest().getLongitude()),
                Angle.fromDegreesLongitude(latLonBox.getNorthEast().getLongitude())
        );
    }

}
