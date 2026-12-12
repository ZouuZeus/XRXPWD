#!/bin/bash
# Generate launcher icons from vector drawable
# Requires: imagemagick, inkscape, or Android Studio Image Asset Studio

# For production, use Android Studio:
# 1. Right-click res folder -> New -> Image Asset
# 2. Asset Type: Launcher Icons (Adaptive & Legacy)
# 3. Source Asset: @drawable/ic_zeus_lightning
# 4. Background Layer: #0A0A0A (zeus_black)
# 5. Foreground Layer: @drawable/ic_zeus_lightning
# 6. Generate

# This script is a placeholder - actual icon generation should be done via Android Studio
# For quick testing, you can copy the vector to mipmap directories as ic_launcher.xml

for dir in hdpi mdpi xhdpi xxhdpi xxxhdpi; do
    cp app/src/main/res/drawable/ic_zeus_lightning.xml \
       app/src/main/res/mipmap-${dir}/ic_launcher.xml
    cp app/src/main/res/drawable/ic_zeus_lightning.xml \
       app/src/main/res/mipmap-${dir}/ic_launcher_round.xml
done

echo "Copied vector drawable as launcher icons (placeholder)"
echo "For production, use Android Studio Image Asset Studio for proper PNG generation"