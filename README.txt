============================
       SWORD HERO
============================

REQUIREMENTS
  Java JDK 11+  ->  https://adoptium.net

RUN
  Windows  :  double-click run.bat
  Linux/Mac:  bash run.sh

CONTROLS
  LEFT / RIGHT (or A / D)  Move
  SPACE                    Jump
  S  /  DOWN               Crouch
  F                        Sword attack
  ESC                      Back to menu
  ENTER                    Confirm / Restart

SCORING
  Survive longer  ->  more score  (~60 pts/sec)
  Kill an enemy   ->  +50 pts bonus
  Reach the goal  ->  +500 pts bonus

  After each run a name-entry screen appears.
  Type your name and press ENTER to save your score.
  Top 10 scores are stored in  scores.dat.
  The leaderboard is visible on the main menu.

FILES
  src/         Java source files
  out/         Compiled classes (auto-created)
  scores.dat   Leaderboard  (auto-created after first run)
  run.sh       Linux/macOS launch script
  run.bat      Windows launch script
============================
