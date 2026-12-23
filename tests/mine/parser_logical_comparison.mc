bool isEligible(int marks, int attendance) {
    return marks == 100 || marks >= 50 && attendance > 80;
}