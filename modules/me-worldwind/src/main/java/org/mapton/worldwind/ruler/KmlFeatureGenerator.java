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
package org.mapton.worldwind.ruler;

import de.micromata.opengis.kml.v_2_2_0.AltitudeMode;
import de.micromata.opengis.kml.v_2_2_0.ColorMode;
import de.micromata.opengis.kml.v_2_2_0.Feature;
import de.micromata.opengis.kml.v_2_2_0.Placemark;
import gov.nasa.worldwind.geom.Position;
import gov.nasa.worldwind.util.measure.MeasureTool;
import java.util.ArrayList;
import javafx.geometry.Point3D;
import org.mapton.api.MKmlCreator;
import se.trixon.almond.swingfx.SwingFxHelper;

/**
 *
 * @author Patrik Karlström
 */
class KmlFeatureGenerator extends MKmlCreator {

    private final String mDescription;
    private final MeasureTool mMeasureTool;
    private final String mTitle;

    KmlFeatureGenerator(String title, String description, MeasureTool measureTool) {
        mTitle = title;
        mDescription = description;
        mMeasureTool = measureTool;
    }

    Feature generate() {
        switch (mMeasureTool.getMeasureShapeType()) {
            case MeasureTool.SHAPE_LINE:
            case MeasureTool.SHAPE_PATH:
                return generateLine();

            case MeasureTool.SHAPE_ELLIPSE:
            case MeasureTool.SHAPE_POLYGON:
            case MeasureTool.SHAPE_SQUARE:
            case MeasureTool.SHAPE_QUAD:
                return generatePolygon();

            case MeasureTool.SHAPE_CIRCLE:
                return generateCircle();

            default:
                return null;
        }
    }

    private Feature generateCircle() {
        Position center = mMeasureTool.getCenterPosition();
        double lat = center.getLatitude().getDegrees();
        double lon = center.getLongitude().getDegrees();
        double radius = mMeasureTool.getHeight() / 2;
        int quality = 100;

        Placemark placemark = createCircle(mTitle, lat, lon, radius, quality, mMeasureTool.getLineWidth(), getColorLine(), getColorFill(), ColorMode.NORMAL, AltitudeMode.CLAMP_TO_GROUND);
        placemark.setDescription(mDescription);

        return placemark;
    }

    private Feature generateLine() {
        Placemark placemark = createLine(mTitle, getCoordinates(), mMeasureTool.getLineWidth(), getColorLine(), AltitudeMode.CLAMP_TO_GROUND);
        placemark.setDescription(mDescription);

        return placemark;
    }

    private Feature generatePolygon() {
        Placemark placemark = createPolygon(mTitle, getCoordinates(), mMeasureTool.getLineWidth(), getColorLine(), getColorFill(), ColorMode.NORMAL, AltitudeMode.CLAMP_TO_GROUND);
        placemark.setDescription(mDescription);

        return placemark;
    }

    private String getColorFill() {
        return SwingFxHelper.colorToHexABGR(mMeasureTool.getFillColor());
    }

    private String getColorLine() {
        return SwingFxHelper.colorToHexABGR(mMeasureTool.getLineColor());
    }

    private ArrayList<Point3D> getCoordinates() {
        ArrayList<Point3D> coordinates = new ArrayList<>();
        for (Position p : mMeasureTool.getPositions()) {
            Point3D c = new Point3D(p.getLongitude().getDegrees(), p.getLatitude().getDegrees(), 0);

            coordinates.add(c);
        }

        return coordinates;
    }
}
