---
title: Bad Pixel Map File Format
description: How to create and configure bad pixel map files
---

AstroImageJ uses bad pixel map files to identify bad pixels in an image and specify how those pixels should be
corrected.

A bad pixel map is a plain-text file containing a list of pixel coordinates and the correction method to apply to them.
Files are in a tab-delimited format and can be created or edited with any text editor.

See the [example](#complete-example) file at the end.

## File Structure

A bad pixel map file begins with a header identifying the file format and its version:

```text
AIJ BAD-PIXEL-MAP
    majorVersion    1
    minorVersion    0
```

The header must be the first line of the file. The major and minor version fields identify the format version.

After the header, the file contains one or more patch definitions. Each patch definition specifies a correction method,
its parameters, and the pixels to which it applies. If parameters are not specified in the file, then the values stored
in preferences will be used instead.

### Tab-delimited format

**All fields must be separated by tab characters (`\t`), not spaces.**

Each line consists of one or more fields:

- The first field identifies a setting or keyword.
- Subsequent fields provide its value or associated parameters.

Blank lines, and lines beginning with `#`, are ignored.

## Patch Definitions

Each patch definition begins with a `patchtype` entry:

```text
patchtype    AVERAGE_FILL
    radius    1    1
    px        3    4
    px        1    2
```

The `patchtype` determines how the specified pixels are corrected.

A patch definition can contain:

1. A `patchtype` declaration.
2. Zero or more configuration options, depending on the patch type.
3. One or more `px` entries identifying pixels to correct.

Each `px` entry specifies the X and Y coordinates of a pixel:

```text
px    3    4
```

Coordinates are specified in the ImageJ coordinate space, with `(0, 0)` being the top left pixel. 

Multiple pixels can be assigned to the same patch definition. A new `patchtype` declaration starts another patch
definition.

## Supported Patch Types

The following patch types are supported.

### AVERAGE_FILL

Replaces each bad pixel with the average of the surrounding good pixels within the specified neighborhood. 
If all pixels in the neighborhood are bad pixels, the specified pixel will be uncorrected.

| Option   | Description                                              |
|----------|----------------------------------------------------------|
| `radius` | Horizontal and vertical neighborhood radii, respectively |

Example:

```text
patchtype    AVERAGE_FILL
    radius    1    1
    px        3    4
    px        1    2
```

The two radius values control the horizontal and vertical extent of the neighborhood used to calculate the replacement
value.

### MEDIAN_FILL

Replaces each bad pixel with the median of the surrounding valid pixels. If all pixels in the neighborhood are bad 
pixels, the specified pixel will be uncorrected.

| Option   | Description                                              |
|----------|----------------------------------------------------------|
| `radius` | Horizontal and vertical neighborhood radii, respectively |

Example:

```text
patchtype    MEDIAN_FILL
    radius    3    3
    px        3    4
```

### FIT_PLANE

Estimates the bad pixel value by fitting a plane to the surrounding image data. For each bad pixel specified, the 
continuous region of bad pixels is identified. The rectangular region that bounds the bad pixels is what the plane is 
fit to.

Example:

```text
patchtype    FIT_PLANE
    px        3    4
    px        1    2
```

### PASS_THROUGH

Leaves the specified pixels unchanged by the bad pixel correction process.

This can be useful for marking the pixels in the image display.

Example:

```text
patchtype    PASS_THROUGH
    px        3    4
```

### FLOOD_FILL

For each bad pixel specified, the continuous region of bad pixels is identified. The median or average of the good 
pixels bordering this region are used to determine the replacement value. All bad pixels in the region will have the 
same value. 

| Option   | Description                                                   |
|----------|---------------------------------------------------------------|
| `median` | Whether to use median-based rather than average-based filling |

Example:

```text
patchtype    FLOOD_FILL
    median    false
    px        3    4
```

The `median` option accepts `true` or `false`.

### NEAREST_NEIGHBOR

Replaces bad pixels using values from their nearest good neighboring pixels.

| Option      | Description                                  |
|-------------|----------------------------------------------|
| `mergeType` | How multiple neighboring values are combined |

Supported `mergeType` values:

- `AVERAGE` – Uses the average of the selected neighboring values.
- `MEDIAN` – Uses the median of the selected neighboring values.
- `FIRST_NEAREST_NEIGHBOR` – Uses the first nearest good pixel value encountered.

Example using the median:

```text
patchtype    NEAREST_NEIGHBOR
    mergeType    MEDIAN
    px           3    4
```

Example using the average:

```text
patchtype    NEAREST_NEIGHBOR
    mergeType    AVERAGE
    px           3    4
```

### CONSTANT_VALUE

Replaces bad pixels with a specified constant value. Photometry ignores pixels with `NaN` values, so this is useful to
simply exclude the bad pixel from photometry.

| Option     | Description                            |
|------------|----------------------------------------|
| `constant` | Value assigned to each bad pixel |

Example:

```text
patchtype    CONSTANT_VALUE
    constant    NaN
    px          3    4
```

The constant can be a numeric value or `NaN`.

## Complete Example

The following example demonstrates every supported patch type and its available configuration options:

```text
AIJ BAD-PIXEL-MAP
    majorVersion    1
    minorVersion    0
patchtype    AVERAGE_FILL
    radius    1    1
    px        3    4
    px        1    2
patchtype    MEDIAN_FILL
    radius    1    1
    px        3    4
    px        1    2
patchtype    AVERAGE_FILL
    radius    3    3
    px        3    4
    px        1    2
patchtype    MEDIAN_FILL
    radius    4    4
    px        3    4
    px        1    2
patchtype    FIT_PLANE
    px        3    4
    px        1    2
patchtype    PASS_THROUGH
    px        3    4
    px        1    2
patchtype    FLOOD_FILL
    median    false
    px        3    4
    px        1    2
patchtype    NEAREST_NEIGHBOR
    mergeType    MEDIAN
    px           3    4
    px           1    2
patchtype    CONSTANT_VALUE
    constant    NaN
    px          3    4
    px          1    2
patchtype    NEAREST_NEIGHBOR
    mergeType    AVERAGE
    px           3    4
    px           1    2
```

**Note:** The example uses the same coordinates for demonstration purposes. In an actual bad pixel map, each pixel
should be assigned to only one correction method.