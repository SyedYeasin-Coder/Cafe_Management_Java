# Cafe Management System

A desktop cafe-menu management application built with Java Swing. It provides a
graphical interface for searching a cafe menu, adding food and drink items,
applying category and price filters, changing the window resolution, resetting
saved data, and retaining menu changes between sessions.

## Application at Startup

![Cafe Management System startup screen](screenshots/startup.png)

## Features

- Persistent menu storage using Java object serialization
- Live partial-name search
- Food and drink category filters
- Vegan, non-vegan, hot-drink, and cold-drink filters
- Maximum-price slider with a $0 to $5000 range
- Mutually exclusive item-type and detail filters
- Menu item cards with name, price, category, and attribute
- ESC-key options overlay
- Configurable window resolution
- Reset confirmation for saved menu data

## Installation and Setup

### Requirements

- Java Development Kit (JDK) 8 or newer
- Windows, macOS, or Linux
- A terminal or IDE that can compile Java Swing applications

Verify the JDK installation:

```powershell
java -version
javac -version
```

### Download or Clone

Clone the repository:

```powershell
git clone <repository-url>
cd CafeManagementSystem
```

Or download the source code as a ZIP file and extract it before continuing.

### Prepare the Application Files

Keep the Java source file and the following images in the same directory:

```text
CafeManagementSystem.java
coffee-cup.png
coffee.png
fast-food.png
biryani.png
Beverage.png
```

The application uses relative image paths, so running it from another working
directory may prevent the images from loading.

### Compile

From the project directory:

```powershell
javac -encoding UTF-8 CafeManagementSystem.java
```

This creates the `.class` files needed to run the application.

### Run

```powershell
java CafeManagementSystem
```

The main window should appear at 850 x 700 pixels by default. If a previously
saved resolution exists, the application restores that size instead.

### IDE Setup

The project can also be opened as a Java project in IntelliJ IDEA, Eclipse, or
Visual Studio Code.

1. Open the `CafeManagementSystem` directory.
2. Make sure the JDK is configured for the project.
3. Open `CafeManagementSystem.java`.
4. Run the `CafeManagementSystem` main class.
5. Run the project from the project directory so image paths resolve correctly.

## Data Storage

Menu items and window settings are stored outside the source-code directory.

The menu is saved in:

```text
<user-home>/.cafe-management-system/menu.dat
```

The window settings are saved in:

```text
<user-home>/.cafe-management-system/settings.properties
```

On Windows, `<user-home>` normally resolves to a path such as:

```text
C:\Users\<YourName>
```

The menu is saved automatically when an item is added and when the app closes.
The file is binary Java serialized data and should not be edited manually.

## Detailed Feature Guide

### Main Window

The interface contains three regions:

- **Top panel:** Displays the application title and coffee-cup icon.
- **Left panel:** Contains search and filter controls.
- **Center panel:** Displays matching menu-item cards.
- **Right panel:** Contains controls for adding a new item.

![Top panel and navigation icon](coffee-cup.png)

### Live Item Search

Use the **Find Item** text field to search by name.

- Search is not case-sensitive.
- Search does not require the complete item name.
- Entering `bir` can match a name such as `Biryani`.
- Entering or removing characters immediately updates the displayed cards.
- Leaving the field empty shows items that match all currently selected filters.

### Show All Items

The **Show All Items** button resets the search field and filters:

- Item type becomes **All Items**
- Details becomes **All Details**
- Maximum price becomes $5000
- All stored menu items become eligible for display

### Item Type Filter

The **Item Type** dropdown has three options:

| Option    | Result                           |
| --------- | -------------------------------- |
| All Items | Includes food and drinks         |
| Food      | Includes only `Food` items     |
| Drinks    | Includes only `Beverage` items |

### Details Filter

The **Details** dropdown changes based on item-type selections.

| Detail      | Applies to | Meaning                               |
| ----------- | ---------- | ------------------------------------- |
| Vegan       | Food       | The selected food is marked vegan     |
| Non-Vegan   | Food       | The selected food is not marked vegan |
| Hot Drinks  | Drinks     | The selected drink is marked hot      |
| Cold Drinks | Drinks     | The selected drink is marked cold     |
| All Details | Both       | The detail filter is not applied      |

To prevent contradictory selections:

- Selecting **Food** disables vegan-conflict options for drinks.
- Selecting **Drinks** disables vegan and non-vegan options.
- Selecting **Vegan** or **Non-Vegan** disables the **Drinks** item type.
- Selecting **Hot Drinks** or **Cold Drinks** disables the **Food** item type.

### Maximum Price Slider

The **Maximum Price** slider restricts results to items whose price is at or below
the selected value.

- Range: $0 to $5000
- Filtering occurs while moving the slider
- Name, item type, and detail filters are combined with the price limit
- An item is only displayed if it satisfies every selected filter

### Menu Item Cards

Each displayed card contains:

- An item image
- The item name
- The item price
- A category label
- One of the following labels:
  - **Vegan** or **Non-Vegan** for food
  - **Hot Drink** or **Cold Drink** for beverages

Food cards use `biryani.png` by default. Drink cards use `Beverage.png`.

![Food item icon](biryani.png)

![Drink item icon](Beverage.png)

### Adding a Food or Drink

Use the controls in the **Add Item** panel on the right:

1. Enter the item name in **Item Name**.
2. Enter a numeric price in **Price**.
3. Select **Food** or **Drinks**.
4. Select **Yes** or **No** for the appropriate detail:
   - Food: **Vegan** or **Non-Vegan**
   - Drinks: **Hot** or **Cold**
5. Select **Confirm**.

The app refuses to add an item if:

- The name is blank or still contains the placeholder
- The price is blank or still contains the placeholder
- The price is not a valid number
- Vegan/hot/cold selection is missing

A successful item is added to the menu, saved to `menu.dat`, and displayed in
the center panel.

### ESC Options Overlay

Press **Esc** while the app is active to open the options overlay.

The overlay contains:

- A **Window Resolution** dropdown
- A **Reset All Menu Data** button
- A **Close** button

Press **Esc** again to close the options overlay.

![Fast food icon](fast-food.png)

### Window Resolution

The resolution dropdown supports:

- 650 x 600
- 850 x 700
- 1024 x 768
- 1280 x 720

Changing the resolution immediately resizes and recenters the app. The selected
resolution is saved and restored the next time the app starts.

### Resetting Menu Data

In the ESC options overlay, select **Reset All Menu Data**.

A confirmation dialog asks before deleting the stored items. Confirming:

- Clears every menu item
- Saves the empty menu
- Clears item cards from the center panel
- Keeps window resolution and application settings unchanged

## Source Overview

| Class                    | Purpose                                                  |
| ------------------------ | -------------------------------------------------------- |
| `MenuItem`             | Base menu-item data with name and price                  |
| `Food`                 | Food item with a vegan/non-vegan attribute               |
| `Beverage`             | Drink item with a hot/cold attribute                     |
| `Menu`                 | Stores and searches the menu-item collection             |
| `WrapLayout`           | Arranges menu cards responsively inside the scroll panel |
| `CafeManagementSystem` | Creates the Swing interface and application behavior     |

## License

This project is protected by a custom restrictive license. No copying,
modification, distribution, personal use, commercial use, academic use, or
derivative use is permitted without prior written permission from the copyright
holder.

See [LICENSE](LICENSE) for the complete terms.
