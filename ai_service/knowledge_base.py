"""
Comprehensive WHO, NBTC India & DGHS Medical Knowledge Base for Blood Education & Transfusion Safety
Authoritative medical information covering all blood groups, blood components, donation procedures,
eligibility, deferrals, pre/post-donation care, haemoglobin, circulation, and safety.
"""

from typing import List, Dict, Any

MEDICAL_KNOWLEDGE_DOCS: List[Dict[str, Any]] = [
    {
        "id": "blood_groups_8_types",
        "title": "The Eight Human Blood Groups & ABO System",
        "category": "blood_groups",
        "keywords": [
            "8 blood groups", "eight blood groups", "types of blood", "abo system", "blood types",
            "blood groups", "what are the blood groups", "how many blood types"
        ],
        "content": (
            "🩸 **The 8 Human Blood Groups & ABO System**\n\n"
            "Human blood is classified into 8 primary groups determined by the **ABO System** and the **Rh (Rhesus) System**:\n\n"
            "1. **O Positive (O+)**: Most prevalent blood group globally (~38% worldwide, ~40% in India). Has no A or B antigens, but possesses the Rh factor. Can donate red cells to O+, A+, B+, and AB+ recipients.\n"
            "2. **O Negative (O-)**: The **Universal Red Blood Cell Donor** (~7% globally, ~1.5% in South Asia). Lacks A, B, and Rh antigens. In acute emergency trauma where a patient's blood type is unknown, O- red blood cells can be safely transfused to any patient.\n"
            "3. **A Positive (A+)**: Second most common type (~34%). Has A and Rh antigens. Can donate red cells to A+ and AB+ recipients.\n"
            "4. **A Negative (A-)**: Has only the A antigen (~6%). Can donate red cells to A+, A-, AB+, and AB- recipients.\n"
            "5. **B Positive (B+)**: Very common in India and South Asia (~30-33%). Has B and Rh antigens. Can donate red cells to B+ and AB+ recipients.\n"
            "6. **B Negative (B-)**: Rare group (~1.5-2%). Has only B antigen. Can donate red cells to B+, B-, AB+, and AB- recipients.\n"
            "7. **AB Positive (AB+)**: The **Universal Red Blood Cell Recipient** (~3-4%). Has A, B, and Rh antigens. Can safely receive red blood cells from all 8 blood groups. Also the **Universal Plasma Donor**.\n"
            "8. **AB Negative (AB-)**: The rarest major blood group (<1% of population). Has A and B antigens but lacks Rh. Can receive red cells from all negative groups (O-, A-, B-, AB-).\n\n"
            "**Source**: *World Health Organization (WHO) Blood Transfusion Safety & NBTC Guidelines.*"
        ),
        "sources": ["WHO Blood Safety & Transfusion", "NBTC National Guidelines"]
    },
    {
        "id": "o_positive_details",
        "title": "O Positive (O+) Blood Group: Compatibility and Role",
        "category": "compatibility",
        "keywords": [
            "what is o+", "what is o positive", "o+ blood", "o positive blood", "about o+", "o+", "o positive",
            "who can donate o+", "can o+ donate to everyone", "can o positive donate to everyone",
            "o+ compatibility", "who can receive o+", "o positive recipient"
        ],
        "content": (
            "🅾️➕ **O Positive (O+) Blood Group Compatibility**\n\n"
            "• **Can O+ donate to everyone?** **No.** O-positive is not a universal donor for all blood types. O-positive red blood cells carry the **Rh(D) protein**, which means they cannot be given to Rh-negative individuals (O-, A-, B-, AB-) because it can trigger an immune antibody response.\n\n"
            "• **Who can O+ donate red cells to?**\n"
            "  - **O Positive (O+)**\n"
            "  - **A Positive (A+)**\n"
            "  - **B Positive (B+)**\n"
            "  - **AB Positive (AB+)**\n"
            "  Because ~85% to 90% of hospital patients are Rh-positive, O+ blood is in exceptionally high daily clinical demand in hospital emergency rooms.\n\n"
            "• **Who can an O+ recipient receive blood from?**\n"
            "  O+ patients have anti-A and anti-B antibodies in their plasma, so they can **only** receive red cells from:\n"
            "  - **O Positive (O+)**\n"
            "  - **O Negative (O-)**\n\n"
            "**Source**: *NBTC Standards for Blood Banks & Blood Transfusion Services.*"
        ),
        "sources": ["NBTC Blood Group Compatibility Chart", "WHO Guidelines"]
    },
    {
        "id": "o_negative_details",
        "title": "O Negative (O-) Blood Group: The Universal Red Cell Donor",
        "category": "compatibility",
        "keywords": [
            "o-", "o negative", "universal donor", "difference between o+ and o-", "what about o-",
            "who can donate o-", "o negative blood type", "why is o- universal"
        ],
        "content": (
            "🅾️➖ **O Negative (O-) Blood Group: Universal Red Cell Donor**\n\n"
            "• **Why is O- the Universal Red Cell Donor?**\n"
            "  O-negative red blood cells have **neither A nor B antigens**, nor the **Rh factor (D antigen)**. Because there are no surface antigens for a recipient's immune system to attack, O- red blood cells can be safely given to recipients of **all 8 blood groups** (O+, O-, A+, A-, B+, B-, AB+, AB-) during acute trauma before hospital cross-matching is completed.\n\n"
            "• **Key Differences Between O+ and O-**:\n"
            "  1. **Rh Factor**: O+ red cells have the Rh(D) protein; O- red cells lack it.\n"
            "  2. **Donor Range**: O- can donate red cells to all 8 blood groups; O+ can only donate to the 4 Rh-positive groups (O+, A+, B+, AB+).\n"
            "  3. **Receiving Compatibility**: An O- recipient can **ONLY receive O- blood**. Receiving O+ blood would cause their body to form anti-Rh antibodies.\n"
            "  4. **Prevalence**: O- is rare (~1.5% in South Asia), making regular voluntary O- donors vital for emergency trauma centers.\n\n"
            "**Source**: *WHO Guidelines on Good Manufacturing Practices for Blood Establishments.*"
        ),
        "sources": ["WHO Blood Safety & Transfusion", "NBTC India Clinical Transfusion"]
    },
    {
        "id": "rh_factor_explained",
        "title": "Rh Factor & Positive vs Negative Blood Groups Explained",
        "category": "blood_groups",
        "keywords": [
            "rh factor", "rhesus factor", "positive vs negative", "positive and negative", "rh positive",
            "rh negative", "what is rh", "rhesus antigen", "rh incompatibility"
        ],
        "content": (
            "🔬 **The Rh Factor: Positive vs. Negative Blood**\n\n"
            "The '+' or '-' sign in your blood type refers to the **Rhesus (Rh) system**, specifically the presence or absence of a protein called the **Rh(D) antigen** on the surface of your red blood cells:\n\n"
            "• **Rh Positive (+)**: You possess the Rh(D) protein (~85-90% of the population). Rh-positive individuals can safely receive either Rh+ or Rh- red blood cells.\n"
            "• **Rh Negative (-)**: You lack the Rh(D) protein (~10-15% globally, ~2-5% in India). Rh-negative individuals must strictly receive Rh- blood. If transfused with Rh+ blood, their immune system produces anti-D antibodies that can cause a severe hemolytic reaction in subsequent transfusions.\n\n"
            "**Clinical Importance in Pregnancy (Rh Incompatibility)**:\n"
            "If an Rh-negative mother carries an Rh-positive fetus, maternal exposure to fetal Rh+ red cells during birth can trigger anti-D antibodies. Doctors routinely administer **Anti-D Immunoglobulin (Rhogam)** during pregnancy and post-delivery to prevent hemolytic disease of the newborn (HDN).\n\n"
            "**Source**: *National Blood Transfusion Council (NBTC) Technical Manual.*"
        ),
        "sources": ["NBTC Technical Guidelines", "WHO Clinical Use of Blood"]
    },
    {
        "id": "ab_blood_groups",
        "title": "AB Positive and AB Negative Blood Compatibility",
        "category": "compatibility",
        "keywords": [
            "ab positive", "ab negative", "ab+", "ab-", "universal recipient", "universal plasma donor",
            "who can receive ab", "who can donate ab"
        ],
        "content": (
            "🆎 **AB Blood Groups: Universal Recipient & Universal Plasma Donor**\n\n"
            "• **AB Positive (AB+) - Universal Red Cell Recipient**:\n"
            "  - Has both A and B antigens and the Rh factor on their red blood cells.\n"
            "  - Has **no anti-A or anti-B antibodies** in their plasma.\n"
            "  - Can safely receive red blood cells of **any blood group** (O-, O+, A-, A+, B-, B+, AB-, AB+).\n"
            "  - Can only donate red cells to AB+ recipients.\n\n"
            "• **AB Plasma - Universal Plasma Donor**:\n"
            "  - AB plasma contains **no anti-A or anti-B antibodies**, meaning AB plasma can be safely transfused to patients of **any blood group** in trauma, severe burns, or clotting disorders.\n\n"
            "• **AB Negative (AB-)**:\n"
            "  - Can receive red cells from all Rh-negative blood groups (O-, A-, B-, AB-).\n"
            "  - Can donate red cells to AB- and AB+ recipients.\n\n"
            "**Source**: *NBTC Clinical Transfusion Standards.*"
        ),
        "sources": ["NBTC Standards for Blood Banks", "WHO Clinical Guidelines"]
    },
    {
        "id": "rare_blood_types",
        "title": "Rare Blood Types: Bombay Blood Group & Rh-null",
        "category": "blood_groups",
        "keywords": [
            "rare blood", "bombay blood", "hh phenotype", "rh null", "golden blood", "rarest blood type"
        ],
        "content": (
            "💎 **Rare Blood Types: Bombay Blood & Rh-Null**\n\n"
            "• **Bombay Blood Group (hh or Oh phenotype)**:\n"
            "  - First discovered in Bombay (Mumbai), India in 1952.\n"
            "  - Individuals with Bombay phenotype lack the **H antigen**, which is the precursor required to build A and B antigens.\n"
            "  - In routine ABO testing, they appear as O group, but their plasma contains strong anti-H antibodies in addition to anti-A and anti-B.\n"
            "  - **Transfusion Rule**: Bombay blood group patients **CANNOT receive standard O- or O+ blood**. They can only safely receive blood from another individual with Bombay phenotype.\n"
            "  - Incidence: ~1 in 10,000 in India, ~1 in a million in Western countries.\n\n"
            "• **Rh-null (Golden Blood)**:\n"
            "  - Red blood cells completely lack all 61 antigens of the Rh system.\n"
            "  - Extremely rare (fewer than 50 people known worldwide).\n"
            "  - Can act as a universal donor for anyone with rare Rh blood types, but an Rh-null individual can only receive Rh-null blood.\n\n"
            "**Source**: *Indian Journal of Haematology and Blood Transfusion & WHO Rare Donor Guidelines.*"
        ),
        "sources": ["Indian Journal of Haematology", "WHO Rare Blood Types"]
    },
    {
        "id": "blood_components_explained",
        "title": "Blood Components: Red Cells, Platelets, Plasma & White Cells",
        "category": "components",
        "keywords": [
            "blood components", "platelets", "plasma", "red blood cells", "white blood cells",
            "erythrocytes", "thrombocytes", "leukocytes", "what is blood made of"
        ],
        "content": (
            "🧪 **Blood Components & Their Medical Roles**\n\n"
            "Whole blood consists of approximately 55% liquid plasma and 45% blood cells. A single donated unit (~350-450 mL) is typically separated into three life-saving components:\n\n"
            "1. **Packed Red Blood Cells (PRBCs / Erythrocytes)**:\n"
            "   - Contain **haemoglobin**, which binds oxygen in the lungs and distributes it to tissues.\n"
            "   - Used for severe anemia, surgical hemorrhage, trauma accidents, and thalassemia.\n"
            "   - Stored at 2°C to 6°C; shelf life is 35 to 42 days.\n\n"
            "2. **Platelets (Thrombocytes)**:\n"
            "   - Tiny cell fragments that initiate blood clotting to stop bleeding.\n"
            "   - Used for dengue patients with low platelet counts (<20,000/µL), cancer chemotherapy, leukemia, and organ transplants.\n"
            "   - Stored at room temperature (20°C-24°C) with continuous gentle agitation; shelf life is **only 5 days**.\n\n"
            "3. **Fresh Frozen Plasma (FFP)**:\n"
            "   - The amber fluid containing clotting factors, albumin, antibodies, and electrolytes.\n"
            "   - Used for severe liver disease, massive burns, coagulopathy, and trauma resuscitation.\n"
            "   - Stored frozen at -30°C or colder; shelf life up to 1 year.\n\n"
            "4. **White Blood Cells (Leukocytes)**:\n"
            "   - Fight infections; usually removed (leukoreduction) from donated units to prevent transfusion reactions.\n\n"
            "**Source**: *WHO Manual on the Management of Blood Components.*"
        ),
        "sources": ["WHO Blood Components", "NBTC Component Separation Guidelines"]
    },
    {
        "id": "blood_circulation_and_system",
        "title": "Blood Circulation: Heart, Arteries, Veins and Capillaries",
        "category": "circulation",
        "keywords": [
            "circulation", "blood circulation", "how blood moves", "arteries", "veins", "capillaries",
            "heart pumping", "cardiovascular system", "oxygen in blood", "blood flow"
        ],
        "content": (
            "💓 **The Human Blood Circulation System**\n\n"
            "An adult has approximately **4.5 to 5.5 litres of blood**, circulating continuously via the cardiovascular system powered by the heart:\n\n"
            "• **Two Main Circuits**:\n"
            "  1. **Pulmonary Circulation**: Deoxygenated blood travels from the right side of the heart through pulmonary arteries to the lungs, absorbs oxygen, releases carbon dioxide, and returns to the left side of the heart.\n"
            "  2. **Systemic Circulation**: The left ventricle pumps oxygen-rich blood into the aorta and arteries to nourish every organ, muscle, and the brain.\n\n"
            "• **Vessel Types**:\n"
            "  - **Arteries**: Thick, muscular vessels carrying oxygen-rich blood under high pressure away from the heart.\n"
            "  - **Capillaries**: Microscopic single-cell-thick vessels where oxygen, nutrients, and waste products are exchanged with tissues.\n"
            "  - **Veins**: Thin-walled vessels with one-way valves that return deoxygenated blood back to the heart under lower pressure. Blood donation is collected from veins (typically the median cubital vein in the inner elbow) because of safe, steady flow.\n\n"
            "**Source**: *Guyton and Hall Textbook of Medical Physiology & WHO Anatomy Resources.*"
        ),
        "sources": ["Medical Physiology", "WHO Anatomy Resources"]
    },
    {
        "id": "haemoglobin_and_blood_levels",
        "title": "What is Haemoglobin? Role, Normal Levels & Iron Guidelines",
        "category": "components",
        "keywords": [
            "what is haemoglobin", "what is hemoglobin", "hemoglobin", "hb level", "iron",
            "anemia", "low hemoglobin", "increase hemoglobin", "hb for donation"
        ],
        "content": (
            "🔬 **What is Haemoglobin (Hb) & Why Does It Matter for Donation?**\n\n"
            "**Haemoglobin** is an iron-rich globular protein located inside red blood cells. It carries oxygen from your lungs to your muscles, heart, and brain, while carrying carbon dioxide back to the lungs.\n\n"
            "• **Minimum Level Required for Blood Donation**:\n"
            "  - **12.5 g/dL (grams per decilitre)** for both male and female donors (as per NBTC and WHO standards).\n"
            "  - Normal biological ranges: Men (13.5 to 17.5 g/dL), Women (12.0 to 15.5 g/dL).\n\n"
            "• **Why 12.5 g/dL is Required**:\n"
            "  Donating a unit of blood temporarily lowers your haemoglobin by approximately 1.0 g/dL. Enforcing the 12.5 g/dL cutoff ensures that the donor will not become anemic post-donation.\n\n"
            "• **How to Boost Haemoglobin Naturally**:\n"
            "  - Dark green leafy vegetables (spinach, moringa, fenugreek).\n"
            "  - Legumes and pulses (chickpeas, kidney beans, dal).\n"
            "  - Dried fruits and seeds (dates, raisins, pumpkin seeds, jaggery).\n"
            "  - Poultry, fish, and eggs for high-bioavailability heme iron.\n"
            "  - Pair iron-rich foods with **Vitamin C** (oranges, lemon, amla) for maximum absorption.\n\n"
            "**Source**: *WHO Haemoglobin Concentrations for the Diagnosis of Anemia & NBTC Screening Rules.*"
        ),
        "sources": ["WHO Anemia Guidelines", "NBTC Donor Screening Standards"]
    },
    {
        "id": "donation_eligibility_criteria",
        "title": "Blood Donation Eligibility Criteria in India (NBTC & WHO)",
        "category": "eligibility",
        "keywords": [
            "eligibility", "can i donate blood", "who can donate blood", "weight for donation",
            "age for donation", "eligibility criteria", "requirements to donate", "rules for donation"
        ],
        "content": (
            "📋 **Blood Donation Eligibility Criteria**\n\n"
            "According to the **National Blood Transfusion Council (NBTC India)** and **WHO guidelines**, a donor must fulfill the following checks before donating:\n\n"
            "• **Age**: 18 to 65 years (first-time donors typically accepted up to 60 years).\n"
            "• **Weight**: Minimum **45 kg** for 350 mL whole blood; minimum **50-55 kg** for 450 mL collection or apheresis (platelets).\n"
            "• **Haemoglobin Level**: Minimum **12.5 g/dL** (tested via copper sulphate or photometer before donation).\n"
            "• **Blood Pressure**: Systolic 100-140 mmHg, Diastolic 60-90 mmHg without medications.\n"
            "• **Pulse**: Regular, between 60 and 100 beats per minute.\n"
            "• **Body Temperature**: Normal oral temperature (<37.5°C or 99.5°F).\n"
            "• **Health Status**: Must feel well and be free from active infections, colds, fever, or recent medical interventions.\n\n"
            "**Source**: *NBTC / DGHS Criteria for Blood Donor Selection and Referral.*"
        ),
        "sources": ["NBTC Criteria for Donor Selection", "DGHS Ministry of Health India"]
    },
    {
        "id": "temporary_deferrals_tattoos_medicines",
        "title": "Temporary Deferral Rules: Tattoos, Dental, Vaccines & Medications",
        "category": "eligibility",
        "keywords": [
            "tattoo", "piercing", "can i donate if i have a tattoo", "dental", "antibiotics",
            "deferral", "how long after tattoo", "vaccines", "medicines before donation", "alcohol"
        ],
        "content": (
            "💉 **Temporary Deferral Guidelines (When to Wait Before Donating)**\n\n"
            "• **Tattoos & Piercings**:\n"
            "  - **Rule**: Must wait **6 months** (NBTC 2020 updated guidelines) to **12 months** after getting a tattoo, cosmetic piercing, microblading, or acupuncture.\n"
            "  - **Medical Reason**: Piercing and tattooing break the skin barrier and carry potential risk of bloodborne viral transmissions (Hepatitis B, C, HIV). The waiting period ensures that any hypothetical viral incubation window has passed so blood bank testing is 100% conclusive.\n\n"
            "• **Dental Procedures**:\n"
            "  - Cleaning, scaling, or minor fillings: Wait **24 to 72 hours**.\n"
            "  - Tooth extraction, root canal, or oral surgery: Wait **7 to 14 days** until full recovery and completion of antibiotics.\n\n"
            "• **Antibiotics & Infections**:\n"
            "  - Wait at least **7 to 14 days** after completing antibiotic treatment and being fully symptom-free.\n\n"
            "• **Alcohol Consumption**:\n"
            "  - Must avoid alcohol for at least **24 hours** before donating.\n\n"
            "• **Vaccinations**:\n"
            "  - COVID-19 / Flu mRNA or inactivated vaccines: Wait **48 hours to 14 days** if feeling healthy.\n"
            "  - Live attenuated vaccines (MMR, Yellow Fever): Wait **4 weeks**.\n"
            "  - Rabies vaccine (post animal bite): Wait **1 year**.\n\n"
            "**Source**: *NBTC National Guidelines for Blood Donor Selection.*"
        ),
        "sources": ["NBTC Blood Donor Selection", "WHO Deferral Standards"]
    },
    {
        "id": "permanent_deferrals",
        "title": "Permanent Deferrals: Conditions That Prevent Donation",
        "category": "eligibility",
        "keywords": [
            "permanent deferral", "who cannot donate blood", "diseases that stop donation",
            "hiv blood donation", "hepatitis blood donation", "cancer blood donation", "heart disease"
        ],
        "content": (
            "🚫 **Permanent Deferral Conditions for Blood Donation**\n\n"
            "To safeguard both the donor and potential transfusion recipients, individuals with the following medical conditions are permanently deferred from blood donation:\n\n"
            "• **Bloodborne Infections**: Confirmed positive test or history of **HIV-1/2**, **Hepatitis B (HBsAg)**, or **Hepatitis C (HCV)**.\n"
            "• **Cardiovascular Disease**: Chronic heart failure, past heart attack (myocardial infarction), coronary bypass surgery, or severe arrhythmias.\n"
            "• **Malignancy / Cancer**: History of leukemia, lymphoma, or active cancer treatment.\n"
            "• **Bleeding Disorders**: Congenital coagulopathies (haemophilia, severe von Willebrand disease).\n"
            "• **Chronic Organ Diseases**: Chronic renal failure, severe liver cirrhosis, or insulin-dependent diabetes with organ complications.\n"
            "• **High-Risk Exposures**: History of intravenous (IV) recreational drug use.\n\n"
            "**Source**: *WHO Blood Donor Selection Guidelines & NBTC Technical Rules.*"
        ),
        "sources": ["WHO Blood Safety Guidelines", "NBTC Technical Manual"]
    },
    {
        "id": "pre_donation_diet_prep",
        "title": "What to Eat and Drink Before Blood Donation",
        "category": "preparation",
        "keywords": [
            "what should i eat", "before donating blood", "preparation", "diet before donation",
            "drink before donation", "fasting", "empty stomach", "how to prepare"
        ],
        "content": (
            "🥗 **What to Eat & Drink Before Blood Donation**\n\n"
            "Proper pre-donation preparation ensures you feel energetic and prevents fainting or lightheadedness:\n\n"
            "• **Hydration (Most Critical)**:\n"
            "  - Drink **500 mL (2 tall glasses)** of water or natural fruit juice 15 to 30 minutes before donation.\n"
            "  - Stay well-hydrated over the preceding 24 hours. Hydration expands plasma volume and maintains blood pressure.\n\n"
            "• **Pre-Donation Meal**:\n"
            "  - **Do NOT donate on an empty stomach.** Eat a wholesome meal 2 to 3 hours before donation.\n"
            "  - Focus on **iron-rich foods**: lentils (dal), spinach, beans, raisins, pomegranate, beetroot, whole grain bread, and eggs/chicken.\n"
            "  - Pair iron foods with **Vitamin C** (oranges, lemon, amla) for enhanced iron absorption.\n\n"
            "• **Foods to Avoid**:\n"
            "  - **Avoid high-fat or greasy meals** (deep-fried foods, fast food, heavy creams) for 12 hours prior. High fat produces lipemic plasma, which interferes with viral testing and can make blood unusable.\n"
            "  - Avoid caffeinated energy drinks right before donating.\n"
            "  - Do **not** smoke for at least 2 hours before donation.\n\n"
            "**Source**: *WHO Guidelines on Assessing Donor Suitability for Blood Donation.*"
        ),
        "sources": ["WHO Blood Safety & Donor Care", "NBTC Donor Education Manual"]
    },
    {
        "id": "post_donation_care_recovery",
        "title": "What Happens After Donating Blood & After-Care Guidelines",
        "category": "care",
        "keywords": [
            "what happens after donating blood", "after donating blood", "post donation care",
            "recovery", "side effects", "weakness", "fainting", "care after donation"
        ],
        "content": (
            "🩹 **What Happens After Donating Blood & Post-Donation Care**\n\n"
            "Donating 350-450 mL of blood removes less than 10% of your body's total blood volume. Your body starts replenishing immediately:\n\n"
            "• **Internal Biological Recovery**:\n"
            "  - **Plasma (fluid volume)**: Restored within **24 to 48 hours** through fluid intake.\n"
            "  - **Platelets & White Cells**: Restored within **48 to 72 hours**.\n"
            "  - **Red Blood Cells & Iron**: Fully regenerated by the bone marrow within **4 to 6 weeks**.\n\n"
            "• **Essential After-Care Rules**:\n"
            "  1. **Rest**: Relax in the observation area for **10 to 15 minutes** and enjoy the provided juice/refreshments.\n"
            "  2. **Bandage**: Keep the adhesive bandage on the venipuncture site for at least **4 to 6 hours** to prevent bruising.\n"
            "  3. **No Heavy Lifting**: Do not lift heavy weights, perform strenuous gym workouts, or strain the donation arm for **24 hours**.\n"
            "  4. **Hydrate**: Drink an extra 4 to 6 glasses of water over the next 24 hours.\n"
            "  5. **If You Feel Dizzy**: Sit down immediately and place your head between your knees, or lie down with your legs elevated until the sensation subsides.\n"
            "  6. **Avoid Smoking & Alcohol**: No smoking for 2 hours; no alcohol for 24 hours.\n\n"
            "**Source**: *NBTC Post-Donation Care and Adverse Donor Reactions Protocol.*"
        ),
        "sources": ["NBTC Post-Donation Protocols", "WHO Transfusion Safety"]
    },
    {
        "id": "donation_frequency_rules",
        "title": "How Often Can You Donate Blood? (Frequency Guidelines)",
        "category": "eligibility",
        "keywords": [
            "how often can i donate blood", "how many times can i donate", "donation frequency",
            "gap between donations", "interval", "months between donation", "waiting period"
        ],
        "content": (
            "🗓️ **Blood Donation Frequency & Waiting Periods**\n\n"
            "The safe interval between donations is strictly regulated to protect donor iron reserves:\n\n"
            "• **Whole Blood Donation**:\n"
            "  - **Men**: Can donate every **90 days (3 months)**, up to **4 times per calendar year**.\n"
            "  - **Women**: Can donate every **120 days (4 months)**, up to **3 times per calendar year**. The longer interval protects women from iron deficiency and depleted ferritin due to regular monthly menstrual blood loss.\n\n"
            "• **Platelet / Apheresis Donation (Plateletpheresis)**:\n"
            "  - Can donate every **14 days (2 weeks)**, up to a maximum of **24 times per year**.\n"
            "  - Since only platelets and a small amount of plasma are collected while red blood cells are returned to the donor, red cell loss is negligible.\n\n"
            "• **Double Red Cell Donation**:\n"
            "  - Requires a waiting period of **180 days (6 months)**.\n\n"
            "**Source**: *National Blood Transfusion Council (NBTC) Criteria for Donor Selection.*"
        ),
        "sources": ["NBTC National Guidelines", "WHO Donor Deferral Standards"]
    },
    {
        "id": "benefits_of_blood_donation",
        "title": "Health Benefits of Regular Voluntary Blood Donation",
        "category": "benefits",
        "keywords": [
            "benefits of blood donation", "why donate blood", "is donating blood good for you",
            "advantages of blood donation", "health benefits"
        ],
        "content": (
            "🌟 **Health Benefits of Blood Donation**\n\n"
            "Besides saving up to three human lives with each donation, regular blood donation offers notable physiological benefits to the donor:\n\n"
            "1. **Free Health Screening**: Before every donation, you receive a complimentary checkup covering pulse, blood pressure, body temperature, haemoglobin level, and confidential screening for 5 major infections (HIV, Hepatitis B & C, Syphilis, Malaria).\n"
            "2. **Stimulates Blood Cell Production**: Removing a small amount of blood triggers your bone marrow to synthesize fresh, healthy red blood cells, enhancing blood circulation.\n"
            "3. **Helps Regulate Iron Levels**: In individuals with excess iron stores (hemochromatosis), regular donation reduces iron accumulation, which is linked to lower oxidative stress and reduced cardiovascular strain.\n"
            "4. **Cardiovascular Health**: Studies suggest that regular donors have lower risks of arterial stiffness and blood pressure spikes.\n"
            "5. **Psychological Well-Being**: Knowing your donation directly saved an accident victim, surgery patient, or cancer patient provides an immense psychological uplift.\n\n"
            "**Source**: *World Health Organization (WHO) & American Red Cross Research.*"
        ),
        "sources": ["WHO Blood Safety & Donor Care", "American Red Cross Health Studies"]
    },
    {
        "id": "donation_procedure_steps",
        "title": "The Step-by-Step Blood Donation Procedure",
        "category": "procedure",
        "keywords": [
            "donation procedure", "how blood donation works", "steps of donation", "what happens during donation",
            "how long does it take", "is blood donation painful", "needle during donation"
        ],
        "content": (
            "⏱️ **Step-by-Step Blood Donation Process (Total Time: ~30-45 minutes)**\n\n"
            "1. **Registration**: Filling out donor details and a confidential health history questionnaire (~10 min).\n"
            "2. **Health Screening**: A medical officer checks your weight, blood pressure, pulse, temperature, and performs a rapid finger-prick test to ensure haemoglobin is ≥12.5 g/dL (~5 min).\n"
            "3. **The Donation (Phlebotomy)**:\n"
            "   - You recline comfortably on a donor chair.\n"
            "   - The phlebotomist sterilizes your inner elbow with antiseptic solution.\n"
            "   - A brand-new, sterile, single-use needle is inserted (you will feel only a momentary 1-second pinch).\n"
            "   - Collecting 350-450 mL takes only **7 to 10 minutes**.\n"
            "4. **Post-Donation Rest & Refreshments**:\n"
            "   - The needle is removed, and a sterile adhesive bandage is applied.\n"
            "   - You sit in the observation lounge for 10-15 minutes, drinking juice and eating snacks to restore fluid volume before leaving.\n\n"
            "**Source**: *NBTC Operating Standards for Blood Establishments.*"
        ),
        "sources": ["NBTC Standards for Blood Banks", "WHO Blood Donation Protocols"]
    },
    {
        "id": "blood_safety_and_testing",
        "title": "Blood Testing, Screening & Safety Standards in Blood Banks",
        "category": "safety",
        "keywords": [
            "blood testing", "is blood tested", "transfusion safety", "infection testing",
            "hiv testing in blood", "hepatitis testing in blood", "screened blood"
        ],
        "content": (
            "🛡️ **How Donated Blood is Tested & Made 100% Safe**\n\n"
            "Every single unit of blood collected by licensed blood banks undergoes rigorous mandatory screening before it is cleared for transfusion:\n\n"
            "• **Mandatory Transfusion-Transmissible Infection (TTI) Testing**:\n"
            "  1. **HIV-1 and HIV-2** (ELISA / Chemiluminescence & NAT)\n"
            "  2. **Hepatitis B Virus (HBV / HBsAg)**\n"
            "  3. **Hepatitis C Virus (HCV)**\n"
            "  4. **Syphilis (VDRL / TPHA)**\n"
            "  5. **Malaria (Antigen / Smear)**\n\n"
            "• **Immunohematology Testing**:\n"
            "  - **ABO Grouping**: Forward and reverse grouping.\n"
            "  - **Rh(D) Typing**: Confirmed with anti-D reagents.\n"
            "  - **Antibody Screening**: Checks for irregular or atypical red cell antibodies.\n"
            "  - **Cross-Matching**: Patient serum is cross-tested directly against donor red cells (major cross-match) to guarantee zero incompatibility before transfusion.\n\n"
            "**Source**: *Drugs and Cosmetics Act (India) Blood Bank Rules & WHO Guidelines.*"
        ),
        "sources": ["Drugs and Cosmetics Rules (India)", "WHO Blood Safety & Quality"]
    },
    {
        "id": "common_myths_and_facts",
        "title": "Common Blood Donation Myths vs. Medical Facts",
        "category": "myths",
        "keywords": [
            "myths", "does it hurt", "infection from donating", "will i get weak", "is blood donation safe",
            "facts about blood donation", "can women donate", "can smokers donate", "can vegetarians donate"
        ],
        "content": (
            "💡 **Debunking Common Blood Donation Myths**\n\n"
            "• **Myth 1: 'Donating blood makes you physically weak or damages immunity.'**\n"
            "  - **Medical Fact**: No. An adult has 4.5 to 5.5 litres of blood. A donation is only ~350-450 mL (less than 10%). Your bone marrow actively produces new cells, replacing plasma within 24-48 hours.\n\n"
            "• **Myth 2: 'You can contract HIV or hepatitis by donating blood.'**\n"
            "  - **Medical Fact**: Completely impossible. Every blood collection uses a brand-new, sterile, sealed, disposable needle and bag set that is opened in front of you and incinerated after a single use.\n\n"
            "• **Myth 3: 'Blood donation is painful.'**\n"
            "  - **Medical Fact**: You will only feel a momentary mild pinch when the sterile needle is inserted. The actual blood collection takes only 7 to 10 minutes and is virtually painless.\n\n"
            "• **Myth 4: 'Smokers or vegetarians cannot donate.'**\n"
            "  - **Medical Fact**: Vegetarians can donate provided their haemoglobin is ≥12.5 g/dL. Smokers can donate as long as they abstain from smoking 2 hours before and after donation.\n\n"
            "• **Myth 5: 'Women cannot donate blood.'**\n"
            "  - **Medical Fact**: Women can safely donate blood every 120 days (4 months) provided they meet the standard weight (≥45 kg) and haemoglobin (≥12.5 g/dL) criteria, and are not currently pregnant or breastfeeding.\n\n"
            "**Source**: *WHO 10 Facts on Blood Transfusion & NBTC Public Awareness Guidelines.*"
        ),
        "sources": ["WHO Blood Safety Facts", "NBTC Educational Resources"]
    },
    {
        "id": "emergency_guidelines",
        "title": "Emergency Blood Transfusion & Acute Trauma Protocols",
        "category": "emergency",
        "keywords": [
            "emergency", "severe accident", "bleeding heavily", "urgent transfusion", "dying",
            "unconscious", "massive hemorrhage", "trauma bleeding", "loss of blood"
        ],
        "content": (
            "🚨 **ACUTE EMERGENCY MEDICAL PROTOCOL**\n\n"
            "If you or someone nearby is experiencing acute traumatic bleeding, massive hemorrhage, or an immediate life-threatening condition:\n\n"
            "1. **Call Emergency Services Immediately**: Dial **112** (National Emergency) or **108** (Ambulance).\n"
            "2. **Direct Pressure**: Apply firm, continuous direct pressure to the open bleeding site using a clean sterile dressing, cloth, or towel.\n"
            "3. **Do Not Wait for Online Chat**: Immediately transport the patient to the nearest Hospital Emergency Department or Level 1 Trauma Center.\n"
            "4. **Emergency Blood Match**: Use the **Emergency Blood Request** feature in this app to broadcast an instant GPS geofence alert to nearby compatible registered donors.\n\n"
            "**Source**: *National Trauma Management Guidelines & WHO Guidelines for Trauma Care.*"
        ),
        "sources": ["National Trauma Guidelines", "WHO Emergency Care Systems"]
    }
]
