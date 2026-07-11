import pandas as pd
import joblib
import json
import sys

# === Load trained model and encoders ===
model = joblib.load("model.pkl")
label_encoders = joblib.load("label_encoder.pkl")

# === Define categorical columns ===
categorical_cols = [
    'Gender',
    'Disease_Type',
    'Physical_Activity_Level',
    'Dietary_Restrictions',
    'Allergies',
    'Preferred_Cuisine'
]

# === Diet mapping (based on model output classes) ===
diet_mapping = {v: k for v, k in enumerate(["Balanced", "Low_Carb", "Low_Sodium"])}

# === Food details for each Indian diet type ===
food_details = {
    "Balanced": {
        "Breakfast": {
            "items": ["Idli with sambar", "Vegetable poha with peanuts", "Oats upma with veggies"],
            "how": "Use minimal oil and salt; include a serving of fruit or milk.",
            "why": "Provides a balance of carbs, protein, and fiber for a steady start.",
            "calories": 400
        },
        "Lunch": {
            "items": ["Chapati with dal and mixed vegetable curry", "Brown rice with rajma and salad", "Curd rice with stir-fried vegetables"],
            "how": "Cook using mustard or olive oil; avoid deep-fried sides.",
            "why": "Ensures energy balance and promotes good digestion.",
            "calories": 600
        },
        "Dinner": {
            "items": ["Vegetable pulao with curd", "Paneer curry with phulka", "Lentil soup with roti and salad"],
            "how": "Keep portions light; reduce oil and avoid rice at night.",
            "why": "A balanced end to the day that supports overnight metabolism.",
            "calories": 480
        },
        "Snacks": {
            "items": ["Roasted chana", "Fruit bowl", "Buttermilk or green tea"],
            "how": "Have light snacks between meals; avoid processed foods.",
            "why": "Keeps you full and prevents overeating at main meals.",
            "calories": 180
        }
    },

    "Low_Carb": {
        "Breakfast": {
            "items": ["Paneer bhurji with sautéed spinach", "Masala omelette with avocado", "Besan chilla with curd"],
            "how": "Cook in ghee or coconut oil; skip bread and sugar.",
            "why": "High protein and healthy fats help maintain satiety with fewer carbs.",
            "calories": 380
        },
        "Lunch": {
            "items": ["Grilled chicken tikka with sautéed vegetables", "Tofu curry with cabbage sabzi", "Egg curry with salad"],
            "how": "Avoid rice and roti; add fiber-rich veggies instead.",
            "why": "Supports fat-burning and maintains muscle without excess carbs.",
            "calories": 550
        },
        "Dinner": {
            "items": ["Fish curry with cucumber salad", "Palak paneer (no rice)", "Vegetable soup with boiled eggs"],
            "how": "Keep it light and protein-rich; use ghee or butter in moderation.",
            "why": "A low-carb dinner helps stabilize blood sugar levels overnight.",
            "calories": 480
        },
        "Snacks": {
            "items": ["Boiled eggs", "Roasted peanuts", "Greek yogurt with flax seeds"],
            "how": "Consume mid-morning or evening when hungry.",
            "why": "Satisfies hunger without raising blood sugar.",
            "calories": 200
        }
    },

    "Low_Sodium": {
        "Breakfast": {
            "items": ["Oats porridge with banana and chia seeds", "Vegetable upma (less salt)", "Fruit smoothie with almond milk"],
            "how": "Avoid adding salt; use herbs or lemon for flavor.",
            "why": "Helps maintain blood pressure and heart health.",
            "calories": 350
        },
        "Lunch": {
            "items": ["Steamed rice with moong dal and boiled vegetables", "Roti with lauki sabzi and curd (no added salt)", "Vegetable khichdi (low sodium)"],
            "how": "Use minimal salt; flavor with coriander, ginger, and cumin.",
            "why": "Supports kidney and heart health by reducing sodium intake.",
            "calories": 500
        },
        "Dinner": {
            "items": ["Vegetable soup with boiled lentils", "Steamed idli with low-salt sambar", "Sauteed vegetables with dal"],
            "how": "Keep dinner light; avoid pickles and papads.",
            "why": "Maintains electrolyte balance and aids digestion.",
            "calories": 420
        },
        "Snacks": {
            "items": ["Unsalted roasted nuts", "Fruit salad", "Coconut water"],
            "how": "Avoid packaged snacks; stick to fresh options.",
            "why": "Provides natural electrolytes and hydration.",
            "calories": 150
        }
    }
}


# === Helper to build detailed meal plan ===
def create_detailed_day(diet_type):
    info = food_details.get(diet_type, food_details["Balanced"])
    return [
        {
            "meal": meal_type,
            "food_items": details.get("items", []),
            "how_to_prepare": details.get("how", ""),
            "why_to_eat": details.get("why", ""),
            "estimated_calories": details.get("calories", 0)
        }
        for meal_type, details in info.items()
    ]


# === Generate Diet Plan ===
def generate_monthly_diet_plan(input_data):
    df = pd.DataFrame([input_data])

    # Encode categorical features
    for col in categorical_cols:
        if col in df.columns:
            le = label_encoders[col]
            df[col] = df[col].apply(lambda x: le.transform([x])[0] if x in le.classes_ else 0)

    # Predict diet type
    code = int(model.predict(df)[0])
    plan_type = diet_mapping.get(code, "Balanced")

    # Generate weekly & monthly plans
    days = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"]
    weekly_plan = [{"day": day, "meals": create_detailed_day(plan_type)} for day in days]

    monthly_plan = []
    for week_num in range(1, 5):
        rotated = weekly_plan[week_num % len(weekly_plan):] + weekly_plan[:week_num % len(weekly_plan)]
        monthly_plan.append({"Week": f"Week {week_num}", "Days": rotated})

    return {
        "diet_type": plan_type,
        "weekly_diet_plan": weekly_plan,
        "monthly_diet_plan": monthly_plan,
        "tips": [
            f"Follow the {plan_type} diet consistently.",
            "Eat home-cooked meals with fresh ingredients.",
            "Avoid processed, fried, or sugary foods.",
            "Drink 2–3 liters of water every day.",
            "Include light exercise (at least 30 mins daily)."
        ]
    }


# === CLI Entrypoint ===
if __name__ == "__main__":
    try:
        # Try to read JSON input from stdin
        raw_input = sys.stdin.read().strip()
        input_data = json.loads(raw_input) if raw_input else {}

        # Default example input (fallback)
        if not input_data:
            input_data = {
                "Age": 69,
                "Gender": "Male",
                "Weight_kg": 101.2,
                "Height_cm": 169,
                "BMI": 35.4,
                "Disease_Type": "Diabetes",
                "Physical_Activity_Level": "Moderate",
                "Daily_Caloric_Intake": 3032,
                "Dietary_Restrictions": "None",
                "Allergies": "Peanuts",
                "Preferred_Cuisine": "Chinese",
                "Weekly_Exercise_Hours": 4.5
            }

        plan = generate_monthly_diet_plan(input_data)
        print(json.dumps(plan, indent=2, ensure_ascii=False))

    except Exception as e:
        print(json.dumps({"error": str(e)}))
        sys.exit(1)
