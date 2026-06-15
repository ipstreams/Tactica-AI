package com.example.data.model

data class ManipulationTechnique(
    val name: String,
    val shortDescription: String,
    val detailedDescription: String,
    val psychologicalTriggers: List<String>,
    val countermeasures: List<String>,
    val severity: String // "MODERATE", "HIGH", "CRITICAL"
)

data class ScenarioAnalysis(
    val title: String,
    val description: String,
    val appliedTechniques: List<String>,
    val tacticsBreakdown: String,
    val protectionPlan: String
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

object EducationalLibrary {
    val techniques = listOf(
        ManipulationTechnique(
            name = "Gaslighting",
            shortDescription = "Coercive strategy to overwrite a victim’s memory, perception, and sanity.",
            detailedDescription = "A highly insidious psychological technique where an individual systematically denies objective realities, conversations, or agreements. Over time, this forces the victim to doubt their own memory, judgment, and sanity, creating an absolute dependence on the manipulator for the 'truth'.",
            psychologicalTriggers = listOf("Cognitive Dissonance", "Need for Validation", "Trust in Authority"),
            countermeasures = listOf(
                "Keep meticulous written logs or backups of agreements.",
                "Seek immediate external confirmation from trusted third parties.",
                "Never argue about the distortion; state your recollection firmly and end the interaction."
            ),
            severity = "CRITICAL"
        ),
        ManipulationTechnique(
            name = "Scarcity",
            shortDescription = "Using artificial time constraints or limited supplies to induce FOMO panic.",
            detailedDescription = "An appeal to the innate fear of missing out (FOMO). By asserting that an opportunity, asset, or space is extremely rare or about to disappear, the manipulator short-circuits rational evaluation in favor of impulsive, defensive action.",
            psychologicalTriggers = listOf("Fear of Loss (Loss Aversion)", "Social Competition", "Impulse Urgency"),
            countermeasures = listOf(
                "Pause and force a 24-hour cooling-off period.",
                "Conduct objective valuation separate from the transaction's timing.",
                "Acknowledge that if an offer is only good 'right now,' it is rarely a good offer."
            ),
            severity = "HIGH"
        ),
        ManipulationTechnique(
            name = "Authority Bias",
            shortDescription = "Using titles, symbols, or attire to demand unquestioned obedience.",
            detailedDescription = "Exploiting the human inclination to follow orders from hierarchical superiors or credentialed experts. Manipulators use uniforms, jargon, academic credentials, or high social status to present statements as unassailable facts.",
            psychologicalTriggers = listOf("Social Conditioning", "Conflict Avoidance", "Delegation of Responsibility"),
            countermeasures = listOf(
                "Distinguish actual subject-matter expertise from irrelevant status symbols.",
                "Ask yourself: 'Is this authority figure acting as a neutral guide, or do they benefit from my compliance?'",
                "Request independent primary sources, rather than relying solely on opinion."
            ),
            severity = "MODERATE"
        ),
        ManipulationTechnique(
            name = "Social Proof",
            shortDescription = "Manipulating standard conformity by alleging 'everyone else is doing it'.",
            detailedDescription = "A behavioral trigger where individuals copy the actions of a majority to establish correct behavior. Manipulators fabricate consensus numbers, show artificial testimonies, or emphasize relative peer compliance to pressure someone into conforming.",
            psychologicalTriggers = listOf("Conformity Bias", "Fear of Isolation", "Safety in Numbers"),
            countermeasures = listOf(
                "Look for synthetic reviews or orchestrated crowd dynamics.",
                "Verify facts individually rather than adopting the consensus of the room.",
                "Acknowledge that popular actions are not inherently moral or rational."
            ),
            severity = "MODERATE"
        ),
        ManipulationTechnique(
            name = "Reciprocity",
            shortDescription = "Using unsolicited favors or small gifts to enforce heavy compliance debt.",
            detailedDescription = "An exploit of the baseline cooperative human urge to return a favor. By providing an unrequested, minor benefit (free appraisal, gift, or emotional detail), the manipulator establishes a massive unspoken psychological debt to extract compliance with a much larger demand.",
            psychologicalTriggers = listOf("Indebtedness Shame", "Prosocial Norms", "Politeness Conditioning"),
            countermeasures = listOf(
                "Reframe the unsolicited favor as a commercial tactic rather than a genuine gift.",
                "Decline unrequested pre-sales benefits politely but firmly.",
                "Recall that you do not owe compliance for a favor you did not request."
            ),
            severity = "HIGH"
        ),
        ManipulationTechnique(
            name = "Anchoring",
            shortDescription = "Introducing a massive baseline to make subsequent high costs look cheap.",
            detailedDescription = "Structuring negotiations by introducing an initial, wildly exaggerated number or standard. This mental anchor distorts all successive calculations, making subsequent unreasonable demands appear highly fair, discountable, and balanced.",
            psychologicalTriggers = listOf("Relative Contrast Bias", "Compromise Conditioning", "Mental Inelasticity"),
            countermeasures = listOf(
                "Perform strict objective research before any price discussions are entered.",
                "If an extreme anchor is presented, reject it instantly. Demand a completely fresh baseline.",
                "Ignore the contrast display entirely; evaluate the cost solely on its absolute merits."
            ),
            severity = "MODERATE"
        ),
        ManipulationTechnique(
            name = "Foot-in-the-Door",
            shortDescription = "Securing small initial agreements to systematically escalate to high-stakes demands.",
            detailedDescription = "A incremental technique where a low-friction, almost trivial initial request is secured to establish consistency. Once you agree, the manipulator uses your desire for self-consistency to escalate to a massive, invasive request you would have otherwise rejected outright.",
            psychologicalTriggers = listOf("Consistency Bias", "Incremental Commitment", "Self-Perception Drift"),
            countermeasures = listOf(
                "Ensure you evaluate every distinct request on its standalone coordinates.",
                "Recognize that your past small agreement does not bind your future choices.",
                "Identify when a request moves from supportive to invasive, and draw a solid boundary."
            ),
            severity = "HIGH"
        ),
        ManipulationTechnique(
            name = "Fear Appeals",
            shortDescription = "Using alarmist predictions and anxiety to force hasty self-protection decisions.",
            detailedDescription = "A threat-centric strategy designed to trigger high levels of personal distress, security panic, or professional anxiety. By framing a worst-case scenario as highly probable and urgent, the manipulator disables logical thought processes to push their solution.",
            psychologicalTriggers = listOf("Primitive Fight-or-Flight", "Risk Aversion", "Anxiety Vulnerability"),
            countermeasures = listOf(
                "Separate the emotional danger projection from the actual probability of occurrence.",
                "Evaluate if the threat is being exaggerated to sell a specific remedy.",
                "Take a deep breath and request independent technical/legal validation."
            ),
            severity = "CRITICAL"
        )
    )

    val scenarios = listOf(
        ScenarioAnalysis(
            title = "The Phantom Lease",
            description = "A leasing agent claims four other candidates are currently drafting security deposits on a flat, urging you to sign instantly without review.",
            appliedTechniques = listOf("Scarcity", "Social Proof"),
            tacticsBreakdown = "The agent uses Scarcity ('limited time, act now') combined with artificial Social Proof ('four other candidates') to trigger Loss Aversion and bypass your lease-agreement inspection.",
            protectionPlan = "Call the bluff. Demand a standard 24-hour review period. If they insist on ignoring your inspection right, consider this a fatal red-flag of landlord misconduct and walk away."
        ),
        ScenarioAnalysis(
            title = "The 'Free' Audit Trap",
            description = "A financial advisor conducts a 'complimentary assessment' of your accounts, flags severe compliance violations, and details a $1,500 consulting package to resolve them.",
            appliedTechniques = listOf("Reciprocity", "Fear Appeals"),
            tacticsBreakdown = "The advisor triggers Reciprocity by providing a 'free' report, then couples it with a severe Fear Appeal (unfounded compliance penalties) to make their costly consulting packages seem cheap and urgent.",
            protectionPlan = "Obtain a second opinion from an unrelated independent CPA. Treat the free audit as advertising material rather than validated advice. Never contract an auditor to fix the identical errors they claim to have discovered."
        ),
        ScenarioAnalysis(
            title = "The Micro-Task Creep",
            description = "A team manager asks if you could quickly join a 10-minute Saturday client sync. Over three months, this transforms into an unpaid 4-hour weekly weekend shift.",
            appliedTechniques = listOf("Foot-in-the-Door"),
            tacticsBreakdown = "The manager secures an initial, painless commitment (10-minute sync). Once agreed, they use Consistency Bias to incrementally expand the requirement, assuming you will comply to maintain 'team player' self-consistency.",
            protectionPlan = "When the task systematically expands, refer back to the original agreement. State clearly: 'I am happy to support special emergencies, but regular weekend operations require a formal shift in hours, compensation, or job scope.'"
        )
    )

    val quizQuestions = listOf(
         QuizQuestion(
             id = 1,
             question = "A sales rep gives you a free luxury thermos before starting a product pitch. Which persuasion trap are they preparing?",
             options = listOf("Gaslighting", "Reciprocity", "Anchoring", "Social Proof"),
             correctAnswerIndex = 1,
             explanation = "By providing a free gift (favor), they trigger the urge of Reciprocity, making it socially uncomfortable for you to reject their subsequent pitch."
         ),
         QuizQuestion(
             id = 2,
             question = "Your partner denies a documented text agreement, asserting you are 'hallucinating conversations again' to confuse you. What is this?",
             options = listOf("Authority Bias", "Gaslighting", "Scarcity", "Foot-in-the-Door"),
             correctAnswerIndex = 1,
             explanation = "This is a classical example of Gaslighting — denying objective evidence to destabilize memory and establish absolute compliance control."
         ),
         QuizQuestion(
             id = 3,
             question = "An online platform shows 'Only 2 tickets left!' with a flashing 3-minute timer next to your purchase screen. This exploits which principle?",
             options = listOf("Scarcity", "Anchoring", "Reciprocity", "Social Proof"),
             correctAnswerIndex = 0,
             explanation = "This exploits Scarcity (urgency through limited quantity and time) to induce FOMO panic and urge an immediate checkout."
         ),
         QuizQuestion(
             id = 4,
             question = "A speaker starts with a $10,000 course offer, waits for groans, then presents a 'limited special' at $499. What tactic is this contrast using?",
             options = listOf("Authority Bias", "Anchoring", "Fear Appeals", "Gaslighting"),
             correctAnswerIndex = 1,
             explanation = "This is Anchoring. The initial massive price anchor ($10,000) makes the subsequent $499 fee look like a cheap and highly rational deal in contrast."
         ),
         QuizQuestion(
             id = 5,
             question = "To reject the 'Foot-in-the-Door' technique, what should a mindful individual do?",
             options = listOf(
                 "Acknowledge authority symbols blindly",
                 "Refuse to keep any digital written records",
                 "Evaluate subsequent requests on their standalone coordinates, independent of past small favors",
                 "Agree to all incremental requests to maintain harmony"
             ),
             correctAnswerIndex = 2,
             explanation = "Evaluating requests on standalone coordinates releases you from the self-consistency pressure used to manipulate you incrementally."
         )
    )
}
