{
  "version": "2.0.0",
  "startPoint": {
    "x": 56,
    "y": 8.25,
    "headingDeg": 90,
    "locked": false,
    "name": "red start"
  },
  "lines": [
    {
      "id": "line-to-right-side",
      "name": "To right side (shoot)",
      "color": "#e15759",
      "kind": "atomic",
      "endPoint": {
        "x": 56,
        "y": 26,
        "name": "right side"
      },
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 90,
        "endDeg": 87.3
      },
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 1000,
      "waitBeforeName": "",
      "waitAfterName": "shoot"
    },
    {
      "id": "line-to-right-side-far",
      "name": "To right side far (shoot)",
      "color": "#e15759",
      "kind": "atomic",
      "endPoint": {
        "x": 92,
        "y": 24,
        "name": "right side far"
      },
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 87.3,
        "endDeg": 135.4
      },
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 1000,
      "waitBeforeName": "",
      "waitAfterName": "shoot"
    },
    {
      "id": "line-to-left-side-far",
      "name": "To left side far (shoot)",
      "color": "#e15759",
      "kind": "atomic",
      "endPoint": {
        "x": 95,
        "y": 118,
        "name": "left side far"
      },
      "controlPoints": [
        {
          "x": 128,
          "y": 71
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 135.4,
        "endDeg": -137.8
      },
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 1000,
      "waitBeforeName": "",
      "waitAfterName": "shoot"
    },
    {
      "id": "line-to-left-side",
      "name": "To left side (shoot)",
      "color": "#e15759",
      "kind": "atomic",
      "endPoint": {
        "x": 56,
        "y": 118,
        "name": "left side"
      },
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": -137.8,
        "endDeg": -87.5
      },
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 1000,
      "waitBeforeName": "",
      "waitAfterName": "shoot"
    }
  ],
  "shapes": [
    {
      "id": "zone-red-left-side",
      "name": "Red zone: LEFT SIDE",
      "vertices": [
        {
          "x": 34,
          "y": 98
        },
        {
          "x": 111,
          "y": 98
        },
        {
          "x": 111,
          "y": 141.5
        },
        {
          "x": 34,
          "y": 141.5
        }
      ],
      "color": "#dc2626",
      "fillColor": "#fca5a5"
    },
    {
      "id": "zone-red-right-side",
      "name": "Red zone: RIGHT SIDE",
      "vertices": [
        {
          "x": 36,
          "y": 0
        },
        {
          "x": 100,
          "y": 0
        },
        {
          "x": 100,
          "y": 48
        },
        {
          "x": 36,
          "y": 48
        }
      ],
      "color": "#dc2626",
      "fillColor": "#fca5a5"
    },
    {
      "id": "cell-red-audience",
      "name": "Red audience CELL (aim point)",
      "vertices": [
        {
          "x": 56.0,
          "y": 56.5
        },
        {
          "x": 59.0,
          "y": 56.5
        },
        {
          "x": 59.0,
          "y": 59.5
        },
        {
          "x": 56.0,
          "y": 59.5
        }
      ],
      "color": "#ca8a04",
      "fillColor": "#facc15"
    },
    {
      "id": "cell-red-back",
      "name": "Red back CELL (aim point)",
      "vertices": [
        {
          "x": 56.0,
          "y": 82.5
        },
        {
          "x": 59.0,
          "y": 82.5
        },
        {
          "x": 59.0,
          "y": 85.5
        },
        {
          "x": 56.0,
          "y": 85.5
        }
      ],
      "color": "#ca8a04",
      "fillColor": "#facc15"
    },
    {
      "id": "aim-red-left-side-back",
      "name": "Red aim: LEFT SIDE -> back CELL",
      "vertices": [
        {
          "x": 72.82,
          "y": 119.61
        },
        {
          "x": 57.82,
          "y": 83.86
        },
        {
          "x": 57.18,
          "y": 84.14
        },
        {
          "x": 72.18,
          "y": 119.89
        }
      ],
      "color": "#ca8a04",
      "fillColor": "#facc15"
    },
    {
      "id": "aim-red-right-side-audience",
      "name": "Red aim: RIGHT SIDE -> audience CELL",
      "vertices": [
        {
          "x": 67.67,
          "y": 23.9
        },
        {
          "x": 57.17,
          "y": 57.9
        },
        {
          "x": 57.83,
          "y": 58.1
        },
        {
          "x": 68.33,
          "y": 24.1
        }
      ],
      "color": "#ca8a04",
      "fillColor": "#facc15"
    },
    {
      "id": "biobuzz-flower-top",
      "name": "Scoring-Side FLOWER",
      "vertices": [
        {
          "x": 43.4,
          "y": 141.5
        },
        {
          "x": 50.1,
          "y": 141.5
        },
        {
          "x": 50.1,
          "y": 139.4
        },
        {
          "x": 46.75,
          "y": 137.7
        },
        {
          "x": 43.4,
          "y": 139.4
        }
      ],
      "color": "#dc2626",
      "fillColor": "#ff6b6b"
    },
    {
      "id": "biobuzz-flower-right",
      "name": "Blue Alliance FLOWER",
      "vertices": [
        {
          "x": 141.5,
          "y": 98.1
        },
        {
          "x": 139.4,
          "y": 98.1
        },
        {
          "x": 137.7,
          "y": 94.75
        },
        {
          "x": 139.4,
          "y": 91.4
        },
        {
          "x": 141.5,
          "y": 91.4
        }
      ],
      "color": "#2563eb",
      "fillColor": "#60a5fa"
    },
    {
      "id": "biobuzz-flower-bottom",
      "name": "Audience-Side FLOWER",
      "vertices": [
        {
          "x": 91.15,
          "y": 0
        },
        {
          "x": 97.8,
          "y": 0
        },
        {
          "x": 97.8,
          "y": 2.1
        },
        {
          "x": 94.5,
          "y": 3.8
        },
        {
          "x": 91.15,
          "y": 2.1
        }
      ],
      "color": "#2563eb",
      "fillColor": "#60a5fa"
    },
    {
      "id": "biobuzz-flower-left",
      "name": "Red Alliance FLOWER",
      "vertices": [
        {
          "x": 0,
          "y": 50.35
        },
        {
          "x": 2.1,
          "y": 50.35
        },
        {
          "x": 3.8,
          "y": 47
        },
        {
          "x": 2.1,
          "y": 43.65
        },
        {
          "x": 0,
          "y": 43.65
        }
      ],
      "color": "#dc2626",
      "fillColor": "#ff6b6b"
    }
  ],
  "sequence": [
    {
      "kind": "path",
      "lineId": "line-to-right-side"
    },
    {
      "kind": "path",
      "lineId": "line-to-right-side-far"
    },
    {
      "kind": "path",
      "lineId": "line-to-left-side-far"
    },
    {
      "kind": "path",
      "lineId": "line-to-left-side"
    }
  ],
  "fieldPoints": [],
  "robot": {
    "forwardVelocity": 75,
    "strafeVelocity": 65,
    "aVelocity": 3.141592653589793,
    "kFriction": 0.1,
    "rLength": 16.5,
    "rWidth": 15.5,
    "drivetrainOffsetX": 0,
    "drivetrainOffsetY": 0,
    "safetyMargin": 1,
    "maxAcceleration": 50,
    "maxDeceleration": 50
  },
  "activePaths": []
}