package org.osmmosques.importer.overpass;

/** An area to limit an import to, in degrees. */
public record BoundingBox(double south, double west, double north, double east) {

    public BoundingBox {
        if (south >= north || west >= east || south < -90 || north > 90 || west < -180 || east > 180) {
            throw new IllegalArgumentException("Not a bounding box (south,west,north,east): "
                    + south + "," + west + "," + north + "," + east);
        }
    }

    /** @param text "south,west,north,east" */
    public static BoundingBox parse(String text) {
        String[] parts = text.split(",");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Expected south,west,north,east but got: " + text);
        }
        return new BoundingBox(Double.parseDouble(parts[0].trim()), Double.parseDouble(parts[1].trim()),
                Double.parseDouble(parts[2].trim()), Double.parseDouble(parts[3].trim()));
    }

    @Override
    public String toString() {
        return south + "," + west + "," + north + "," + east;
    }
}
