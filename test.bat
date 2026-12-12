@echo off
rem Runs one node's suites locally - the client's own integrated server, a dedicated server, or both -
rem after asking which nodes and how they should run. The single-node counterpart of
rem scripts\test_all_nodes.sh: same suite set, same shape checks, and as many nodes as you name, in one
rem Gradle invocation so the tree is only configured once.
rem
rem Every question has a default; Enter accepts it, and a list question takes commas (1.21.4,1.21.1)
rem or spaces (fabric forge) to run every version/loader combination in series. The answers become
rem the three switches a local run needs: MINECHECK_VISIBLE (draw the frames in a window),
rem MINECHECK_TARGET_TPS (pace the server to a rate an eye can follow; -1 or blank is uncapped) and
rem MINECHECK_TESTS (run only the named in-script tests, which is how one test is re-run without
rem sitting through the whole suite).
rem
rem Usage: test.bat
setlocal enabledelayedexpansion
cd /d "%~dp0"

if not exist versions.json (
  echo No versions.json here: run this from the repository.>&2
  exit /b 1
)

rem A node is "<version>-<loader>" and versions.json lists every one of them, so a combination it
rem does not list is a typo, not a node this build can run.
call :ask "Minecraft versions" "1.21.4" versions
call :ask "Loaders" "fabric" loaders

call :ask "Run: integrated, dedicated or both" "both" side
if /i "%side%"=="i" goto sideclient
if /i "%side%"=="integrated" goto sideclient
if /i "%side%"=="integ" goto sideclient
if /i "%side%"=="d" goto sideserver
if /i "%side%"=="dedicated" goto sideserver
if /i "%side%"=="ded" goto sideserver
if "%side%"=="" goto sideboth
if /i "%side%"=="b" goto sideboth
if /i "%side%"=="both" goto sideboth
echo Unknown answer "%side%": say integrated, dedicated or both.>&2
exit /b 2
:sideclient
set "suffix=-client"
set "what=the client's integrated server"
goto sideok
:sideserver
set "suffix=-server"
set "what=a dedicated server"
goto sideok
:sideboth
set "suffix="
set "what=both sides, client first"
:sideok

set "visible=false"
call :ask "Show the game's window (y/N)" "n" window
if /i "%window%"=="y" set "visible=true"
if /i "%window%"=="yes" set "visible=true"

call :ask "Server ticks per second (-1 = uncapped)" "-1" tps
if not defined tps set "tps=-1"

rem The suite's own tests to keep, by name. Blank or `all` leaves the plan alone and runs them all; a
rem count then asks for that many names. The suites name their tests, so a failing one is re-run by
rem typing its name here instead of by trimming the script.
call :ask "Tests to run: all, or a list/count of names" "all" answer
set "tests="
if /i "%answer%"=="all" goto testskip
if "%answer%"=="" goto testskip
echo %answer%| findstr /r "^[0-9][0-9]*$" >nul
if errorlevel 1 goto testlist
set /a i=1
:testloop
if %i% gtr %answer% goto testskip
call :ask "Test %i%" "" name
if defined name (
  if defined tests (
    set "tests=!tests!,!name!"
  ) else (
    set "tests=!name!"
  )
)
set /a i+=1
goto testloop
:testlist
for %%t in (%answer%) do (
  if defined tests (
    set "tests=!tests!,%%t"
  ) else (
    set "tests=%%t"
  )
)
:testskip

set "tasks="
set "nodes="
set "missing="
rem The pattern starts without a quote on purpose: cmd has no `\"` escape, so a search like
rem /c:"\"<node>:" leaves the redirections below as file names findstr tries to open.
for %%v in (%versions%) do (
  for %%l in (%loaders%) do (
    findstr /c:"%%v-%%l:" versions.json >nul 2>&1
    if errorlevel 1 (
      set "missing=!missing! %%v-%%l"
    ) else (
      set "nodes=!nodes! %%v-%%l"
      set "tasks=!tasks! :test:%%v-%%l%suffix%"
    )
  )
)
if defined missing (
  echo No node^(s^):!missing!>&2
  echo Those are the nodes versions.json lists:>&2
  findstr /c:"gradle.kts" versions.json >&2
  exit /b 2
)

rem A daemon started before these variables existed would launch the game without them, so the run
rem starts from a fresh one.
call gradlew.bat --stop >nul 2>&1

echo.
echo nodes  %nodes%
echo runs  %tasks% (%what%)
echo window %visible%
echo tps    %tps%
if defined tests (echo tests  %tests%) else (echo tests  the suite's own plan)
echo.

set "MINECHECK_VISIBLE=%visible%"
set "MINECHECK_TARGET_TPS=%tps%"
if defined tests (
  set "MINECHECK_TESTS=%tests%"
  call gradlew.bat %tasks% "-Pminecheck.visible=%visible%" "-Pminecheck.tests=%tests%"
) else (
  call gradlew.bat %tasks% "-Pminecheck.visible=%visible%"
)
exit /b %errorlevel%

:ask
rem :ask <prompt> <default> <variable>
setlocal
set "_answer="
set /p "_answer=%~1 [%~2]: "
if not defined _answer set "_answer=%~2"
endlocal & set "%~3=%_answer%" & exit /b 0
