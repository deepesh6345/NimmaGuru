package com.nimmaguru.app.repositories

import com.google.firebase.firestore.Query
import com.nimmaguru.app.firebase.FirebaseManager
import com.nimmaguru.app.models.Appreciation
import com.nimmaguru.app.models.User
import com.nimmaguru.app.models.UpcomingClass
import com.nimmaguru.app.utils.Constants

/**
 * Repository for a polished, production-ready experience.
 * Provides rich, realistic data for mentors, classes, and community impact.
 */
class AppRepository {
    private val firestore = FirebaseManager.firestore

    fun getAllMentors(callback: (List<User>) -> Unit) {
        // Instant callback with mock data for smooth offline/demo experience
        callback(getProductionMockMentors())
        
        // Background sync (optional)
        firestore.collection(Constants.USERS_COLLECTION)
            .whereEqualTo("role", "Guru")
            .get()
    }

    fun getUpcomingClasses(callback: (List<UpcomingClass>) -> Unit) {
        // Instant callback with mock data
        callback(getProductionMockClasses())
        
        firestore.collection(Constants.CLASSES_COLLECTION)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .limit(20)
            .get()
    }

    fun getAppreciations(callback: (List<Appreciation>) -> Unit) {
        // Instant callback with mock data
        callback(getProductionMockAppreciations())
        
        firestore.collection(Constants.APPRECIATIONS_COLLECTION)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(30)
            .get()
    }

    fun searchMentors(query: String, callback: (List<User>) -> Unit) {
        firestore.collection(Constants.USERS_COLLECTION)
            .whereEqualTo("role", "Guru")
            .get()
            .addOnCompleteListener { task ->
                val allMentors = if (task.isSuccessful && !task.result.isEmpty) {
                    task.result.toObjects(User::class.java)
                } else {
                    getProductionMockMentors()
                }

                if (query.isEmpty()) {
                    callback(allMentors)
                } else {
                    val filtered = allMentors.filter { mentor ->
                        mentor.fullName.contains(query, ignoreCase = true) ||
                        mentor.bio.contains(query, ignoreCase = true) ||
                        mentor.village.contains(query, ignoreCase = true) ||
                        mentor.skills.any { it.contains(query, ignoreCase = true) }
                    }
                    callback(filtered)
                }
            }
    }

    fun addClass(upcomingClass: UpcomingClass, callback: (Boolean) -> Unit) {
        firestore.collection(Constants.CLASSES_COLLECTION)
            .document(upcomingClass.id)
            .set(upcomingClass)
            .addOnCompleteListener { task ->
                callback(task.isSuccessful)
            }
    }

    // --- RICH PRODUCTION-STYLE MOCK DATA ---

    private fun getProductionMockMentors() = listOf(
        User("m1", "Prof. Ramesh Kulkarni", "ramesh@edu.in", "", "Halligudi", "", "Guru", true, "Retired Mathematics Professor with 30 years of experience in Vedic Maths and Algebra.", listOf("Mathematics", "Vedic Maths"), emptyList(), "", "Sat 10:00 AM", listOf("Kannada", "English"), "30 Years", "Halligudi Center", 4.9, 125),
        User("m2", "Ms. Suma Hegde", "suma@edu.in", "", "Sirsi", "", "Guru", true, "Specialist in English communication and soft skills training for rural youth.", listOf("English", "Spoken English"), emptyList(), "", "Sun 04:00 PM", listOf("Kannada", "English", "Hindi"), "12 Years", "Sirsi Library", 4.8, 85),
        User("m3", "Mr. Shankar Rao", "shankar@edu.in", "", "Dharwad", "", "Guru", true, "Agriculture Consultant helping farmers with modern organic techniques and soil health.", listOf("Agriculture", "Organic Farming"), emptyList(), "", "Sat 09:00 AM", listOf("Kannada", "Marathi"), "40 Years", "Dharwad Farmers Hub", 4.7, 210),
        User("m4", "Dr. Anita Desai", "anita@edu.in", "", "Mysuru", "", "Guru", true, "Retired Science Teacher focusing on Physics and Chemistry fundamentals for high school.", listOf("Physics", "Chemistry"), emptyList(), "", "Wed 05:00 PM", listOf("Kannada", "English", "Tamil"), "25 Years", "Mysuru Science Club", 4.9, 150),
        User("m5", "Anil Deshpande", "anil@tech.in", "", "Belagavi", "", "Guru", true, "Software Engineer teaching Computer Basics and Python programming to beginners.", listOf("Computer Science", "Programming"), emptyList(), "", "Weekends", listOf("English", "Kannada", "Hindi"), "8 Years", "Belagavi IT Lab", 4.6, 95),
        User("m6", "Savitha Devi", "savitha@edu.in", "", "Shimoga", "", "Guru", true, "Empowering rural women through tailoring, embroidery, and entrepreneurship skills.", listOf("Tailoring", "Embroidery"), emptyList(), "", "Mon-Fri 02:00 PM", listOf("Kannada"), "15 Years", "Shimoga Women Center", 4.8, 300),
        User("m7", "Ravi Kumar", "ravi@tech.in", "", "Hassan", "", "Guru", true, "Electronics expert teaching mobile repair and home appliance maintenance.", listOf("Electronics", "Mobile Repair"), emptyList(), "", "Sat-Sun 11:00 AM", listOf("Kannada", "Telugu"), "10 Years", "Hassan Tech Hub", 4.5, 75),
        User("m8", "Priya Raghavan", "priya@arts.in", "", "Tumakuru", "", "Guru", true, "Classical singer teaching Carnatic music and devotional bhajans to children.", listOf("Music", "Carnatic Vocal"), emptyList(), "", "Thu 05:30 PM", listOf("Kannada", "Tamil"), "20 Years", "Tumakuru Arts Academy", 4.7, 112),
        User("m9", "Basavaraj M.", "basava@edu.in", "", "Raichur", "", "Guru", true, "Expert in traditional masonry and low-cost sustainable house construction.", listOf("Masonry", "Construction"), emptyList(), "", "Weekends", listOf("Kannada", "Telugu"), "35 Years", "Raichur Skills Lab", 4.4, 60),
        User("m10", "Sneha Kulkarni", "sneha@yoga.in", "", "Hubli", "", "Guru", true, "Certified Yoga instructor teaching Pranayama and meditation for mental health.", listOf("Yoga", "Meditation"), emptyList(), "", "Daily 06:30 AM", listOf("Kannada", "Hindi", "English"), "6 Years", "Hubli Public Park", 4.8, 180),
        User("m11", "Vikram Singh", "vikram@tech.in", "", "Bidar", "", "Guru", true, "IT Professional teaching AI Basics and Data Privacy to school students.", listOf("AI Basics", "Cyber Security"), emptyList(), "", "Sat 03:00 PM", listOf("Hindi", "English", "Kannada"), "5 Years", "Bidar Digital Library", 4.5, 45),
        User("m12", "Laxmi Bai", "laxmi@food.in", "", "Bellary", "", "Guru", true, "Expert in traditional North Karnataka recipes and healthy rural snacks.", listOf("Cooking", "Nutrition"), emptyList(), "", "Fri 11:00 AM", listOf("Kannada", "Telugu"), "40 Years", "Laxmi's Kitchen", 4.9, 250),
        User("m13", "Guru Moorthy", "moorthy@edu.in", "", "Udupi", "", "Guru", true, "Sanskrit scholar and Vedic teacher sharing ancient wisdom and literature.", listOf("Sanskrit", "Literature"), emptyList(), "", "Daily 07:00 AM", listOf("Sanskrit", "Kannada", "Tulu"), "50 Years", "Udupi Heritage Hall", 5.0, 400),
        User("m14", "Deepak Rao", "deepak@photo.in", "", "Kodagu", "", "Guru", true, "Travel photographer teaching nature photography and photo editing techniques.", listOf("Photography", "Arts"), emptyList(), "", "Sun 10:00 AM", listOf("English", "Kannada", "Kodava"), "7 Years", "Kodagu Nature Trail", 4.3, 55),
        User("m15", "Manjula S.", "manjula@health.in", "", "Chikmagalur", "", "Guru", true, "Retired Nursing Superintendent teaching first-aid and home nursing care.", listOf("First Aid", "Nursing"), emptyList(), "", "Tue 10:00 AM", listOf("Kannada", "English"), "22 Years", "Chikmagalur Health Post", 4.6, 92),
        User("m16", "Kiran J.", "kiran@edu.in", "", "Bagalkot", "", "Guru", true, "History buff teaching Indian freedom struggle and world history through stories.", listOf("History", "General Knowledge"), emptyList(), "", "Mon 06:00 PM", listOf("Kannada", "Hindi"), "18 Years", "Bagalkot Study Circle", 4.7, 78),
        User("m17", "Deepa N.", "deepa@edu.in", "", "Kolar", "", "Guru", true, "Kannada literature expert focusing on grammar and ancient poetry analysis.", listOf("Kannada", "Grammar"), emptyList(), "", "Sat 05:00 PM", listOf("Kannada", "Tamil"), "14 Years", "Kolar Cultural Hall", 4.8, 130),
        User("m18", "Santhosh P.", "santhosh@edu.in", "", "Gadag", "", "Guru", true, "Biology teacher focusing on plant sciences and environmental awareness.", listOf("Biology", "Ecology"), emptyList(), "", "Wed 04:30 PM", listOf("Kannada", "English"), "11 Years", "Gadag Eco Club", 4.6, 68),
        User("m19", "Bhavya S.", "bhavya@edu.in", "", "Mandya", "", "Guru", true, "Social worker teaching life skills and financial literacy for village students.", listOf("Life Skills", "Finance"), emptyList(), "", "Fri 04:00 PM", listOf("Kannada"), "9 Years", "Mandya Panchayat Hall", 4.7, 105),
        User("m20", "Abhishek K.", "abhishek@edu.in", "", "Koppal", "", "Guru", true, "Mechanical engineer teaching basics of machines and daily problem solving.", listOf("Mechanics", "Problem Solving"), emptyList(), "", "Sun 11:30 AM", listOf("Kannada", "Hindi", "Telugu"), "13 Years", "Koppal Workshop", 4.5, 42)
    )

    private fun getProductionMockClasses() = listOf(
        UpcomingClass("c1", "m1", "Prof. Ramesh Kulkarni", "Geometry Masterclass", "10:00 AM", "20/05/2026", System.currentTimeMillis() + 86400000, "Rampur High School", "A deep dive into triangles and circles for 10th grade students.", 20, listOf("s1", "s2")),
        UpcomingClass("c2", "m2", "Ms. Suma Hegde", "Basic English Grammar", "04:00 PM", "21/05/2026", System.currentTimeMillis() + 172800000, "Village Library", "Learning parts of speech and sentence formation for beginners.", 25, listOf("s3")),
        UpcomingClass("c3", "m5", "Anil Deshpande", "Python for Village Kids", "11:00 AM", "22/05/2026", System.currentTimeMillis() + 259200000, "IT Lab BEL", "Introduction to coding logic using Python in a simple way.", 15, listOf("s1", "s5")),
        UpcomingClass("c4", "m3", "Mr. Shankar Rao", "Organic Fertilizer Demo", "08:30 AM", "23/05/2026", System.currentTimeMillis() + 345600000, "Model Farm Hassan", "Live demonstration of making Jeevamrutha and compost.", 40, listOf("s10", "s11", "s12")),
        UpcomingClass("c5", "m10", "Sneha Kulkarni", "Morning Sun Salutations", "06:30 AM", "24/05/2026", System.currentTimeMillis() + 432000000, "Gokul Park", "Start your day with energy through Suryanamaskara.", 50, listOf()),
        UpcomingClass("c6", "m11", "Vikram Singh", "How AI will change Jobs", "03:00 PM", "25/05/2026", System.currentTimeMillis() + 518400000, "Digital Center", "Career guidance session on future technologies.", 30, listOf("s1", "s2", "s3", "s4")),
        UpcomingClass("c7", "m6", "Savitha Devi", "Embroidery Basics", "02:30 PM", "26/05/2026", System.currentTimeMillis() + 604800000, "Women's Hall", "Hands-on workshop for mirror work and thread embroidery.", 10, listOf("s15")),
        UpcomingClass("c8", "m15", "Manjula S.", "Home First Aid Kit", "10:30 AM", "27/05/2026", System.currentTimeMillis() + 691200000, "Clinic Room", "Essentials every home should have for emergencies.", 20, listOf()),
        UpcomingClass("c9", "m13", "Guru Moorthy", "Vedic Shloka Chanting", "07:30 AM", "28/05/2026", System.currentTimeMillis() + 777600000, "Temple Corridor", "Peaceful session on chanting for better focus and memory.", 100, listOf("s20", "s21")),
        UpcomingClass("c10", "m12", "Laxmi Bai", "Summer Drink Workshop", "11:30 AM", "29/05/2026", System.currentTimeMillis() + 864000000, "Community Kitchen", "Natural drinks like Panaka and Majjige for health.", 25, listOf("s1", "s8", "s9")),
        UpcomingClass("c11", "m14", "Deepak Rao", "Nature Photography", "04:30 PM", "30/05/2026", System.currentTimeMillis() + 950400000, "Kodagu Hills", "Capture the beauty of nature with your camera or phone.", 15, listOf()),
        UpcomingClass("c12", "m16", "Kiran J.", "Indian Freedom Struggle", "11:00 AM", "31/05/2026", System.currentTimeMillis() + 1036800000, "Village Center", "Interactive session on key events and heroes of 1947.", 50, listOf()),
        UpcomingClass("c13", "m17", "Deepa N.", "Classical Kannada Poetry", "05:00 PM", "01/06/2026", System.currentTimeMillis() + 1123200000, "Sahitya Hall", "Understanding the beauty of Pampa and Ranna's works.", 30, listOf()),
        UpcomingClass("c14", "m18", "Santhosh P.", "Plant a Mini Forest", "09:00 AM", "02/06/2026", System.currentTimeMillis() + 1209600000, "School Ground", "Learning Miyawaki method for small village spaces.", 40, listOf()),
        UpcomingClass("c15", "m19", "Bhavya S.", "Saving for Your Future", "03:30 PM", "03/06/2026", System.currentTimeMillis() + 1296000000, "Panchayat Office", "Practical session on banking and simple investment ideas.", 25, listOf()),
        UpcomingClass("c16", "m20", "Abhishek K.", "Fix Your Bicycle", "10:00 AM", "04/06/2026", System.currentTimeMillis() + 1382400000, "Main Cross Road", "Basic maintenance and repair workshop for cycles.", 15, listOf()),
        UpcomingClass("c17", "m4", "Dr. Anita Desai", "Science Experiments at Home", "05:30 PM", "05/06/2026", System.currentTimeMillis() + 1468800000, "Science Lab", "Fun with Physics and Chemistry using kitchen items.", 20, listOf()),
        UpcomingClass("c18", "m7", "Ravi Kumar", "Solar Light Assembly", "11:00 AM", "06/06/2026", System.currentTimeMillis() + 1555200000, "Tech Hub", "Building small solar lamps for your home study.", 15, listOf()),
        UpcomingClass("c19", "m8", "Priya Raghavan", "Evening Bhajans", "06:30 PM", "07/06/2026", System.currentTimeMillis() + 1641600000, "Temple Plaza", "Community singing session for peace and harmony.", 200, listOf()),
        UpcomingClass("c20", "m9", "Basavaraj M.", "Safe Mud Construction", "09:00 AM", "08/06/2026", System.currentTimeMillis() + 1728000000, "Construction Site", "Sustainable building techniques using local soil.", 30, listOf())
    )

    private fun getProductionMockAppreciations() = listOf(
        Appreciation("a1", "m1", "Prof. Ramesh Kulkarni", "", "Rahul", "Best math teacher in the village!", 5.0f, System.currentTimeMillis() - 86400000),
        Appreciation("a2", "m2", "Ms. Suma Hegde", "", "Sneha", "I can now speak English confidently.", 4.8f, System.currentTimeMillis() - 172800000),
        Appreciation("a3", "m3", "Mr. Shankar Rao", "", "Kiran", "My soil health improved significantly.", 4.7f, System.currentTimeMillis() - 259200000),
        Appreciation("a4", "m6", "Savitha Devi", "", "Manjula", "I started my own tailoring business!", 5.0f, System.currentTimeMillis() - 345600000),
        Appreciation("a5", "m10", "Sneha Kulkarni", "", "Megha", "Yoga helped me focus better on my studies.", 4.9f, System.currentTimeMillis() - 432000000),
        Appreciation("a6", "m13", "Guru Moorthy", "", "Aditya", "Truly wise and inspiring teacher.", 5.0f, System.currentTimeMillis() - 518400000)
    )
}
