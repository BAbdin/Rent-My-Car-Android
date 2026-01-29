#!/bin/bash

# Script to move documentation files to docs folder
# Run this from the Android project root directory

echo "Moving documentation files to docs/ folder..."

# Create docs directory if it doesn't exist
mkdir -p docs

# Move all markdown documentation files to docs/
mv ARCHITECTURE.md docs/ 2>/dev/null
mv ARCHITECTURE_DIAGRAMS.md docs/ 2>/dev/null
mv API_INTEGRATION.md docs/ 2>/dev/null
mv DEPENDENCIES.md docs/ 2>/dev/null
mv DOCUMENTATION_INDEX.md docs/ 2>/dev/null
mv GUIDELINES.md docs/ 2>/dev/null
mv IMPLEMENTATION_TODOS.md docs/ 2>/dev/null
mv PROJECT_SETUP_SUMMARY.md docs/ 2>/dev/null
mv PROJECT_STRUCTURE.md docs/ 2>/dev/null
mv QUICKSTART.md docs/ 2>/dev/null
mv TESTING.md docs/ 2>/dev/null

# Keep README.md in root
echo "Moved documentation files to docs/ folder"
echo "README.md remains in root directory"
echo "Done!"
