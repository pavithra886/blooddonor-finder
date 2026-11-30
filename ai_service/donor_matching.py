from typing import Dict, List, Set

# Medically Approved Compatibility Matrix
# Maps Recipient Blood Group -> List of Compatible Donor Blood Groups
COMPATIBLE_DONORS_FOR_RECIPIENT: Dict[str, List[str]] = {
    "O-":  ["O-"],
    "O+":  ["O+", "O-"],
    "A-":  ["A-", "O-"],
    "A+":  ["A+", "A-", "O+", "O-"],
    "B-":  ["B-", "O-"],
    "B+":  ["B+", "B-", "O+", "O-"],
    "AB-": ["AB-", "A-", "B-", "O-"],
    "AB+": ["AB+", "AB-", "A+", "A-", "B+", "B-", "O+", "O-"]
}

def get_compatible_donor_groups(recipient_group: str) -> List[str]:
    """Returns list of medically approved compatible donor blood groups."""
    clean = recipient_group.strip().upper()
    return COMPATIBLE_DONORS_FOR_RECIPIENT.get(clean, [clean])

def is_medically_compatible(donor_group: str, recipient_group: str) -> bool:
    """Checks whether a donor blood group is medically safe for a recipient."""
    allowed = get_compatible_donor_groups(recipient_group)
    return donor_group.strip().upper() in allowed

def calculate_donor_match_score(
    donor_group: str,
    recipient_group: str,
    distance_km: float,
    days_rested: int = 120,
    is_available: bool = True
) -> int:
    """
    Computes transparent multi-factor matching score (0 to 100):
    1. Blood Group Compatibility (max 40 pts): Exact match = 40, Compatible = 30
    2. Proximity Factor (max 30 pts): Exponential decay over 25km
    3. Medical Rest Interval (max 20 pts): >= 90 days = 20 pts, 60-89 = 10 pts, <60 = 0 pts
    4. Reliability / Availability (max 10 pts): 10 pts if actively available
    """
    if not is_medically_compatible(donor_group, recipient_group):
        return 0

    # 1. Blood Compatibility Points
    exact = (donor_group.strip().upper() == recipient_group.strip().upper())
    blood_score = 40 if exact else 30

    # 2. Distance Points
    dist_factor = max(0.0, 1.0 - (distance_km / 25.0))
    dist_score = int(round(30.0 * (dist_factor ** 1.3)))

    # 3. Medical Rest Interval (minimum 90 days required between donations)
    if days_rested >= 90:
        rest_score = 20
    elif days_rested >= 60:
        rest_score = 10
    else:
        rest_score = 0

    # 4. Availability
    avail_score = 10 if is_available else 0

    return min(100, blood_score + dist_score + rest_score + avail_score)

