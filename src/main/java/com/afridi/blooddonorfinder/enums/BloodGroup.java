package com.afridi.blooddonorfinder.enums;

import java.util.List;

public enum BloodGroup {
    A_POSITIVE,
    A_NEGATIVE,
    B_POSITIVE,
    B_NEGATIVE,
    AB_POSITIVE,
    AB_NEGATIVE,
    O_POSITIVE,
    O_NEGATIVE;
    /**
     * Returns the blood groups that can GIVE blood to a person who needs this group.
     * Example: a person who needs A_NEGATIVE can receive from A_NEGATIVE and O_NEGATIVE.
     */
    public List<BloodGroup> getCompatibleDonorGroups() {
        return switch (this) {
            case A_POSITIVE -> List.of(A_POSITIVE, A_NEGATIVE, O_POSITIVE, O_NEGATIVE);
            case A_NEGATIVE -> List.of(A_NEGATIVE, O_NEGATIVE);
            case B_POSITIVE -> List.of(B_POSITIVE, B_NEGATIVE, O_POSITIVE, O_NEGATIVE);
            case B_NEGATIVE -> List.of(B_NEGATIVE, O_NEGATIVE);
            case AB_POSITIVE -> List.of(values());
            case AB_NEGATIVE -> List.of(AB_NEGATIVE, A_NEGATIVE, B_NEGATIVE, O_NEGATIVE);
            case O_POSITIVE -> List.of(O_POSITIVE, O_NEGATIVE);
            case O_NEGATIVE -> List.of(O_NEGATIVE);
        };
    }
    }