import numpy as np
import pandas as pd
import json
import joblib
import sys

model = joblib.load("model.pkl")
label_encoder = joblib.load("label_encoder.pkl")

feature_order = ["Weight", "Height", "Age", "Gender", "BMI"]

def calculate_bmi(weight, height):
    try:
        return round(weight / (height ** 2), 2)
    except ZeroDivisionError:
        return 0.0

exercise_details = {
    "Burpees": {"how": "Start in a standing position, drop into a squat, kick your feet back into a push-up, then jump up explosively.", "why": "A full-body exercise that improves cardiovascular fitness and burns calories quickly.", "calories": 12},
    "Cycling": {"how": "Maintain moderate speed for 30–45 minutes; keep your back straight and pedal steadily.", "why": "Strengthens lower body muscles and improves heart health.", "calories": 10},
    "Push-ups": {"how": "Keep your hands shoulder-width apart and body straight. Lower yourself until your chest nearly touches the floor.", "why": "Builds upper body strength, especially chest, shoulders, and triceps.", "calories": 8},
    "Squats": {"how": "Stand with feet shoulder-width apart, lower hips until thighs are parallel to the ground, then stand back up.", "why": "Targets glutes, quads, and hamstrings — essential for lower body strength.", "calories": 9},
    "Plank": {"how": "Hold your body in a straight line, supported by forearms and toes. Engage your core throughout.", "why": "Improves core strength and stability.", "calories": 6},
    "Running": {"how": "Maintain steady pace for 25–40 minutes; warm up before and cool down after.", "why": "Enhances endurance, heart health, and fat burning.", "calories": 13},
    "Jump Rope": {"how": "Jump lightly over the rope using your wrists for motion. Maintain rhythm for 10–15 minutes.", "why": "Great for coordination, balance, and cardiovascular health.", "calories": 11},
    "Stretching": {"how": "Perform dynamic stretches before and static stretches after your workout.", "why": "Improves flexibility, reduces muscle stiffness, and prevents injuries.", "calories": 5},
    "Yoga": {"how": "Perform a sequence of poses like Sun Salutation, Warrior, and Tree Pose for 30–40 minutes.", "why": "Increases flexibility, improves posture, and relieves stress.", "calories": 7},
    "Weightlifting": {"how": "Focus on compound lifts (Squats, Deadlifts, Bench Press). Gradually increase weights each week.", "why": "Builds muscle mass, boosts metabolism, and strengthens bones.", "calories": 10}
}

def create_detailed_day(exercises):
    day_plan = []
    for ex in exercises:
        info = exercise_details.get(ex, {})
        day_plan.append({
            "exercise": ex,
            "how_to_do": info.get("how", "No details available."),
            "why_to_do": info.get("why", "No details available."),
            "estimated_calories": info.get("calories", 0) * 10
        })
    return day_plan

def generate_personalized_plan(example_input):
    example_input = example_input.copy()

    if "BMI" not in example_input or not example_input["BMI"]:
        example_input["BMI"] = calculate_bmi(example_input["Weight"], example_input["Height"])

    if not isinstance(example_input["Gender"], int):
        example_input["Gender"] = int(label_encoder.transform([example_input["Gender"]])[0])

    df_input = pd.DataFrame([example_input], columns=feature_order)
    code = int(model.predict(df_input)[0])

    category_map = {
        0: "Light Activity",
        1: "Moderate Activity",
        2: "High Activity",
        3: "Yoga",
        4: "Cardio + Strength",
        5: "HIIT",
        6: "Strength Training"
    }
    predicted_category = category_map.get(code, "Light Activity")

    weekly_template = {
        "HIIT": [["Burpees", "Jump Rope", "Plank"], ["Running", "Squats"], ["Cycling", "Push-ups"], ["Burpees", "Plank"], ["Jump Rope", "Squats"], ["Running"], ["Stretching"]],
        "Cardio + Strength": [["Cycling", "Squats", "Push-ups"], ["Running", "Plank"], ["Jump Rope", "Weightlifting"], ["Yoga", "Stretching"], ["Cycling", "Push-ups"], ["Squats", "Burpees"], ["Active Rest"]],
        "Strength Training": [["Weightlifting", "Squats"], ["Push-ups", "Plank"], ["Weightlifting", "Burpees"], ["Running", "Stretching"], ["Weightlifting"], ["Squats", "Plank"], ["Active Rest"]],
        "Yoga": [["Yoga"], ["Yoga", "Stretching"], ["Yoga"], ["Yoga", "Breathing"], ["Yoga"], ["Yoga", "Stretching"], ["Meditation"]],
        "High Activity": [["Running", "Burpees"], ["Cycling", "Squats"], ["Push-ups", "Plank"], ["Running"], ["Jump Rope", "Burpees"], ["Weightlifting"], ["Stretching"]],
        "Moderate Activity": [["Cycling", "Stretching"], ["Push-ups", "Squats"], ["Running"], ["Yoga", "Stretching"], ["Cycling"], ["Plank", "Burpees"], ["Active Rest"]],
        "Light Activity": [["Walking", "Stretching"], ["Yoga"], ["Stretching"], ["Walking"], ["Yoga", "Stretching"], ["Breathing Exercises"], ["Active Rest"]]
    }

    selected_template = weekly_template.get(predicted_category, weekly_template["Light Activity"])

    monthly_plan = []
    for week in range(1, 5):
        week_plan = []
        for i, exercises in enumerate(selected_template, start=1):
            week_plan.append({
                "day": f"Day {i}",
                "intensity": "High" if predicted_category in ["HIIT", "Strength Training", "High Activity"] else "Medium",
                "details": create_detailed_day(exercises)
            })
        monthly_plan.append({
            "week_number": week,
            "focus": f"Week {week} — Progression in {predicted_category}",
            "plan": week_plan
        })

    bmi_value = calculate_bmi(example_input["Weight"], example_input["Height"])
    summary = f"Based on your BMI ({bmi_value}), the model recommends a {predicted_category} plan with 4-week progression."
    motivational_tip = "Train smart, eat well, and stay hydrated. Consistency beats intensity!"

    return {
        "predicted_category": predicted_category,
        "bmi_value": bmi_value,
        "summary": summary,
        "exercise_overview": f"This program emphasizes {predicted_category.lower()} routines to match your body composition.",
        "monthly_plan": monthly_plan,
        "motivational_tip": motivational_tip
    }

if __name__ == "__main__":
    try:
        input_data = json.loads(sys.stdin.read() or '{}')
        if not input_data:
            input_data = {"Weight": 61, "Height": 1.59, "Gender": "Female", "Age": 25}
        plan = generate_personalized_plan(input_data)
        print(json.dumps(plan, indent=2, ensure_ascii=False))
    except Exception as e:
        print(json.dumps({"error": str(e)}))
        sys.exit(1)
