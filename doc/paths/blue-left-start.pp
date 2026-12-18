{
  "version": "2.0.0",
  "startPoint": {
    "x": 113.0,
    "y": 8.25,
    "headingDeg": 90,
    "locked": false,
    "name": "blue left start"
  },
  "lines": [
    {
      "id": "line-blue-left-to-shoot",
      "name": "Blue Left start to shoot",
      "color": "#e15759",
      "kind": "atomic",
      "endPoint": {
        "x": 85.5,
        "y": 26.0,
        "name": "blue left shoot"
      },
      "controlPoints": [
        {
          "x": 113.0,
          "y": 26.0
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 90,
        "endDeg": 92.7
      },
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 3000,
      "waitBeforeName": "",
      "waitAfterName": "shoot"
    },
    {
      "id": "line-blue-left-shoot-to-park",
      "name": "Blue Left shoot to park",
      "color": "#4e79a7",
      "kind": "atomic",
      "endPoint": {
        "x": 129.75,
        "y": 35.5,
        "name": "blue park"
      },
      "controlPoints": [
        {
          "x": 121.5,
          "y": 40.0
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 92.7,
        "endDeg": 90
      },
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": ""
    }
  ],
  "shapes": [
    {
      "id": "biobuzz-red-hive",
      "name": "Red HIVE",
      "vertices": [
        {
          "x": 46,
          "y": 50
        },
        {
          "x": 48.6,
          "y": 50
        },
        {
          "x": 48.6,
          "y": 91.4
        },
        {
          "x": 46,
          "y": 91.4
        }
      ],
      "color": "#dc2626",
      "fillColor": "#ff6b6b"
    },
    {
      "id": "biobuzz-blue-hive",
      "name": "Blue HIVE",
      "vertices": [
        {
          "x": 96.5,
          "y": 91.4
        },
        {
          "x": 93.9,
          "y": 91.4
        },
        {
          "x": 93.9,
          "y": 50
        },
        {
          "x": 96.5,
          "y": 50
        }
      ],
      "color": "#2563eb",
      "fillColor": "#60a5fa"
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
      "lineId": "line-blue-left-to-shoot"
    },
    {
      "kind": "path",
      "lineId": "line-blue-left-shoot-to-park"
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