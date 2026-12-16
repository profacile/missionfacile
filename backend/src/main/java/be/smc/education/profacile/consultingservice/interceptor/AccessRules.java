package be.smc.education.profacile.consultingservice.interceptor;

/**
 * Access rules for Consulting Service based on roles
 */
public class AccessRules {

    /**
     * Checks if a role can create missions
     */
    public static boolean canCreateMission(String role) {
        return "CLIENT".equals(role) || "ADMIN".equals(role);
    }

    /**
     * Checks if a role can apply to missions
     */
    public static boolean canApplyToMission(String role) {
        return "CONSULTANT".equals(role) || "ADMIN".equals(role);
    }

    /**
     * Checks if a role can rate missions
     */
    public static boolean canRateMission(String role) {
        return "CLIENT".equals(role); // Only companies
    }

    /**
     * Checks if a role can manage contracts
     */
    public static boolean canManageContracts(String role) {
        return "CONSULTANT".equals(role) || "CLIENT".equals(role) || "ADMIN".equals(role);
    }

    /**
     * Checks if a role can select consultants
     */
    public static boolean canSelectConsultant(String role) {
        return "CLIENT".equals(role) || "ADMIN".equals(role);
    }

    /**
     * Checks if user has company affiliation (B2B specific)
     */
    public static boolean requiresCompanyAffiliation(String role) {
        return "CLIENT".equals(role);
    }

    /**
     * Checks if consultant profile must be verified
     */
    public static boolean requiresConsultantVerification(String role) {
        return "CONSULTANT".equals(role);
    }
}