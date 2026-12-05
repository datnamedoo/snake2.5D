# Snake-2.5D 
This is an implementation of the classic game snake, with an added DDA based raycasting rendering pipeline. It is not yet complete, and there is a lot of stuff I want to add/fix (see Project Goals). Currently everything is playable, but the UI is lacking. I will update the README and provide better documentation once the project has progressed further.

![Game Example](assets/earlyGameScreen.png)

## Project Goals:
Implement Snake Game Logic - Mostly Complete
Implement General Game Features - Incomplete
Implement DDA Based Rendering - Complete
Implement Tile Based 2D Rendering - Complete
Implement Input Buffered Controls - Complete
Implement Clean JavaFX UI - Incomplete
Implement Camera Interpolation - Incomplete
Implement A* Snake Algorithm - Incomplete

**note - a big thing I wanted to work on in this project was keeping my classes decoupled. I ported and refactored my DDA rendering loop from a previous raycasting based game engine I was working on, and I noticed one of my main issues was how linked together all my individual classes were. So, I tried to make everything, especially my rendering systems, as agnostic as possible. Whether I was successful or not, I suppose I am not the one to decide haha.

## Setup:
Requires JavaFX and Maven to be installed.

## Screenshot from Previous Engine:
![Previous Engine](assets/raycasterStill.png)

