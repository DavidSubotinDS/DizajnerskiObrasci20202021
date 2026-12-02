# 2D Graphics Editor

**Student:** David Subotin IT40/2022

**Course:** "Dizajnerski Obrasci"

**Technology:** Java, Swing

## Assignment Scope

- Drawing shapes with independently selected outline and fill colors using `JColorChooser`.
- Rendering a circle with a transparent hole.
- Using English names for classes, methods, and variables.
- Adding, editing, and deleting hexagons through an adapter for the provided library.
- Supporting undo and redo, with buttons enabled according to the available history.
- Recording drawing actions, selection changes, shape ordering, undo, and redo in a visible log.
- Saving and loading serialized drawings and text logs.
- Reconstructing drawings from a log one command at a time through user interaction.
- Changing shape order with To Front, To Back, Bring To Front, and Bring To Back.
- Displaying the active outline and fill colors and allowing users to change them.
- Supporting multiple selection and enabling Delete and Modify according to the selection.

## Required Architecture and Design Patterns

| Architecture / Pattern | Purpose |
| --- | --- |
| MVC | Separate drawing data, Swing rendering, and user interaction. |
| Adapter | Integrate the external hexagon library with the application's shapes. |
| Command | Represent reversible drawing operations and support undo/redo. |
| Prototype | Preserve independent copies of shape states. |
| Strategy | Provide text-log and serialized-drawing storage strategies. |
| Observer | Update the availability of actions when the selection changes. |

## Drawing Tools

- **Point** (default): one left click adds a red point.
- **Line**: two left clicks add a red line; the first click alone draws nothing.
- Switching tools or pressing **Escape** cancels an unfinished line without removing completed shapes.
  Escape keeps the active tool; clicking the already selected tool keeps the pending start.
- Right and middle clicks are ignored.

The controller owns tool selection and the pending start; only completed shapes enter the model.
The view renders the model, and Swing interactions run on the EDT.
Escape is bound at window level so it also works with toolbar focus.