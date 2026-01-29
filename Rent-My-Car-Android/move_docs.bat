@echo off
REM Script to move documentation files to docs folder
REM Run this from the Android project root directory

echo Moving documentation files to docs\ folder...

REM Create docs directory if it doesn't exist
if not exist docs mkdir docs

REM Move all markdown documentation files to docs\
move ARCHITECTURE.md docs\ 2>nul
move ARCHITECTURE_DIAGRAMS.md docs\ 2>nul
move API_INTEGRATION.md docs\ 2>nul
move DEPENDENCIES.md docs\ 2>nul
move DOCUMENTATION_INDEX.md docs\ 2>nul
move GUIDELINES.md docs\ 2>nul
move IMPLEMENTATION_TODOS.md docs\ 2>nul
move PROJECT_SETUP_SUMMARY.md docs\ 2>nul
move PROJECT_STRUCTURE.md docs\ 2>nul
move QUICKSTART.md docs\ 2>nul
move TESTING.md docs\ 2>nul

REM Keep README.md in root
echo Moved documentation files to docs\ folder
echo README.md remains in root directory
echo Done!
pause
