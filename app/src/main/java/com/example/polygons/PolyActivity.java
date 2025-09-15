// Copyright 2020 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.example.polygons;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.location.Location;
import android.util.Log;



import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CustomCap;
import com.google.android.gms.maps.model.Dash;
import com.google.android.gms.maps.model.Dot;
import com.google.android.gms.maps.model.Gap;
import com.google.android.gms.maps.model.JointType;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.PatternItem;
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolygonOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

import com.google.maps.android.data.Geometry;
import com.google.maps.android.data.kml.KmlContainer;
import com.google.maps.android.data.kml.KmlLayer;
import com.google.maps.android.data.kml.KmlPlacemark;

import com.google.android.gms.maps.model.RoundCap;
import java.io.IOException;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import com.google.maps.android.data.kml.KmlLayer;
import org.xmlpull.v1.XmlPullParserException;




/**
 * An activity that displays a Google map with polylines to represent paths or routes,
 * and polygons to represent areas.
 */
// [START maps_poly_activity_on_map_ready]
public class PolyActivity extends AppCompatActivity
        implements
                OnMapReadyCallback,
                GoogleMap.OnPolylineClickListener,
                GoogleMap.OnPolygonClickListener {

    // [START EXCLUDE]
    // [START maps_poly_activity_get_map_async]

    private GoogleMap googleMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Retrieve the content view that renders the map.
        setContentView(R.layout.activity_maps);

        // Get the SupportMapFragment and request notification when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }
    // [END maps_poly_activity_get_map_async]

    /**
     * Manipulates the map when it's available.
     * The API invokes this callback when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera.
     * In this tutorial, we add polylines and polygons to represent routes and areas on the map.
     */
    // [END EXCLUDE]
    @Override
    public void onMapReady(GoogleMap googleMap) {

        // Add polylines to the map.
        // Polylines are useful to show a route or some other connection between points.
        // [START maps_poly_activity_add_polyline_set_tag]
        // [START maps_poly_activity_add_polyline]


        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(19.4326, -99.1332), 12));


        List<LatLng> routeCoords = new ArrayList<>();



            try {
                // Cargar el archivo KML desde res/raw/batman.kml
                KmlLayer kmlLayer = new KmlLayer(googleMap, R.raw.batman, getApplicationContext());
                kmlLayer.addLayerToMap();  //agregar al mapa

                // Recorrer los placemark del KML
                for (KmlContainer container : kmlLayer.getContainers()) {
                    for (KmlPlacemark placemark : container.getPlacemarks()) {
                        Geometry geometry = placemark.getGeometry();

                        //extraer las coordenadas con LineString
                        if ("LineString".equals(geometry.getGeometryType())) {
                            @SuppressWarnings("unchecked")
                            List<LatLng> coords = (List<LatLng>) geometry.getGeometryObject();
                            routeCoords.addAll(coords);  //guardar en estructura routeCoords para analisis posterior

                            // Cerrar el contorno si no está cerrado
                            if (!coords.get(0).equals(coords.get(coords.size() - 1))) {
                                coords.add(coords.get(0));
                            }

                            //  Dibujar polígono relleno estilo Batman polygonOptions con borde negro y relleno transparente
                            PolygonOptions batmanPolygon = new PolygonOptions()
                                    .addAll(coords)
                                    .strokeColor(Color.BLACK)
                                    .strokeWidth(4f)
                                    .fillColor(Color.argb(100, 0, 0, 0)); // Negro semitransparente

                            googleMap.addPolygon(batmanPolygon);

                            //  Añadir marcadores de inicio, fin e intermedios
                            if (!coords.isEmpty()) {
                                LatLng startPoint = coords.get(0);
                                LatLng endPoint = coords.get(coords.size() - 1);

                                googleMap.addMarker(new MarkerOptions()
                                        .position(startPoint)
                                        .title("Inicio")
                                        .snippet("Hora: 08:00 AM"));

                                googleMap.addMarker(new MarkerOptions()
                                        .position(endPoint)
                                        .title("Fin")
                                        .snippet("Hora: 09:15 AM"));

                                if (coords.size() > 5) {
                                    googleMap.addMarker(new MarkerOptions()
                                            .position(coords.get(2))
                                            .title("Punto Intermedio 1")
                                            .snippet("Parada técnica"));

                                    googleMap.addMarker(new MarkerOptions()
                                            .position(coords.get(4))
                                            .title("Punto Intermedio 2")
                                            .snippet("Punto de control"));
                                }
                                //se centra la camara en el inicio
                                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(startPoint, 14f));
                            }
                        }
                    }
                }

            } catch (XmlPullParserException | IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error cargando KML: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }

        //Calcular estadísticas básicas
        float totalDistance = 0f;
        for (int i = 0; i < routeCoords.size() - 1; i++) {
            float[] results = new float[1];
            Location.distanceBetween(    //Distancia acumulada
                    routeCoords.get(i).latitude, routeCoords.get(i).longitude,
                    routeCoords.get(i + 1).latitude, routeCoords.get(i + 1).longitude,
                    results
            );
            totalDistance += results[0];
        }

        int totalPoints = routeCoords.size();
        int secondsPerPoint = 5; // Simulación: cada punto = 5s segundos por punto
        int totalTimeSeconds = totalPoints * secondsPerPoint;

        float averageSpeedMps = totalTimeSeconds > 0 ? totalDistance / totalTimeSeconds : 0;
        float averageSpeedKph = (averageSpeedMps * 3600) / 1000;

        //  Resumen en logcat
        if (!routeCoords.isEmpty()) {
            String resumen = "Resumen del recorrido:\n" +
                    "Puntos: " + totalPoints + "\n" +
                    "Distancia total: " + totalDistance + " m\n" +
                    "Tiempo estimado: " + totalTimeSeconds + " s\n" +
                    "Velocidad promedio: " + averageSpeedKph + " km/h\n" +
                    "Inicio: " + routeCoords.get(0) + "\n" +
                    "Fin: " + routeCoords.get(routeCoords.size() - 1);

            Log.i("Resumen", resumen);
        }
    }

    // [END maps_poly_activity_on_map_ready]

    // [START maps_poly_activity_style_polyline]
    private static final int COLOR_BLACK_ARGB = 0xff000000;
    private static final int POLYLINE_STROKE_WIDTH_PX = 12;

    /**
     * Styles the polyline, based on type.
     * @param polyline The polyline object that needs styling.
     */
    private void stylePolyline(Polyline polyline) {
        String type = "";
        // Get the data object stored with the polyline.
        if (polyline.getTag() != null) {
            type = polyline.getTag().toString();
        }

        switch (type) {
            // If no type is given, allow the API to use the default.
            case "A":
                // Use a custom bitmap as the cap at the start of the line.
                polyline.setStartCap(
                        new CustomCap(
                                BitmapDescriptorFactory.fromResource(R.drawable.ic_arrow), 10));
                break;
            case "B":
                // Use a round cap at the start of the line.
                polyline.setStartCap(new RoundCap());
                break;
        }

        polyline.setEndCap(new RoundCap());
        polyline.setWidth(POLYLINE_STROKE_WIDTH_PX);
        polyline.setColor(COLOR_BLACK_ARGB);
        polyline.setJointType(JointType.ROUND);
    }
    // [END maps_poly_activity_style_polyline]

    // [START maps_poly_activity_on_polyline_click]
    private static final int PATTERN_GAP_LENGTH_PX = 20;
    private static final PatternItem DOT = new Dot();
    private static final PatternItem GAP = new Gap(PATTERN_GAP_LENGTH_PX);

    // Create a stroke pattern of a gap followed by a dot.
    private static final List<PatternItem> PATTERN_POLYLINE_DOTTED = Arrays.asList(GAP, DOT);

    /**
     * Listens for clicks on a polyline.
     * @param polyline The polyline object that the user has clicked.
     */
    @Override
    public void onPolylineClick(Polyline polyline) {
        // Flip from solid stroke to dotted stroke pattern.
        if ((polyline.getPattern() == null) || (!polyline.getPattern().contains(DOT))) {
            polyline.setPattern(PATTERN_POLYLINE_DOTTED);
        } else {
            // The default pattern is a solid stroke.
            polyline.setPattern(null);
        }

        Toast.makeText(this, "Route type " + polyline.getTag().toString(),
                Toast.LENGTH_SHORT).show();
    }
    // [END maps_poly_activity_on_polyline_click]

    /**
     * Listens for clicks on a polygon.
     * @param polygon The polygon object that the user has clicked.
     */
    @Override
    public void onPolygonClick(Polygon polygon) {
        // Flip the values of the red, green, and blue components of the polygon's color.
        int color = polygon.getStrokeColor() ^ 0x00ffffff;
        polygon.setStrokeColor(color);
        color = polygon.getFillColor() ^ 0x00ffffff;
        polygon.setFillColor(color);

        Toast.makeText(this, "Area type " + polygon.getTag().toString(), Toast.LENGTH_SHORT).show();
    }

    // [START maps_poly_activity_style_polygon]
    private static final int COLOR_WHITE_ARGB = 0xffffffff;
    private static final int COLOR_DARK_GREEN_ARGB = 0xff388E3C;
    private static final int COLOR_LIGHT_GREEN_ARGB = 0xff81C784;
    private static final int COLOR_DARK_ORANGE_ARGB = 0xffF57F17;
    private static final int COLOR_LIGHT_ORANGE_ARGB = 0xffF9A825;

    private static final int POLYGON_STROKE_WIDTH_PX = 8;
    private static final int PATTERN_DASH_LENGTH_PX = 20;
    private static final PatternItem DASH = new Dash(PATTERN_DASH_LENGTH_PX);

    // Create a stroke pattern of a gap followed by a dash.
    private static final List<PatternItem> PATTERN_POLYGON_ALPHA = Arrays.asList(GAP, DASH);

    // Create a stroke pattern of a dot followed by a gap, a dash, and another gap.
    private static final List<PatternItem> PATTERN_POLYGON_BETA =
        Arrays.asList(DOT, GAP, DASH, GAP);

    /**
     * Styles the polygon, based on type.
     * @param polygon The polygon object that needs styling.
     */
    private void stylePolygon(Polygon polygon) {
        String type = "";
        // Get the data object stored with the polygon.
        if (polygon.getTag() != null) {
            type = polygon.getTag().toString();
        }

        List<PatternItem> pattern = null;
        int strokeColor = COLOR_BLACK_ARGB;
        int fillColor = COLOR_WHITE_ARGB;

        switch (type) {
            // If no type is given, allow the API to use the default.
            case "alpha":
                // Apply a stroke pattern to render a dashed line, and define colors.
                pattern = PATTERN_POLYGON_ALPHA;
                strokeColor = COLOR_DARK_GREEN_ARGB;
                fillColor = COLOR_LIGHT_GREEN_ARGB;
                break;
            case "beta":
                // Apply a stroke pattern to render a line of dots and dashes, and define colors.
                pattern = PATTERN_POLYGON_BETA;
                strokeColor = COLOR_DARK_ORANGE_ARGB;
                fillColor = COLOR_LIGHT_ORANGE_ARGB;
                break;
        }

        polygon.setStrokePattern(pattern);
        polygon.setStrokeWidth(POLYGON_STROKE_WIDTH_PX);
        polygon.setStrokeColor(strokeColor);
        polygon.setFillColor(fillColor);
    }
    // [END maps_poly_activity_style_polygon]
}
