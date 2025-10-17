package com.partha.eposscraper.model

data class MissingEntry(
    val src: String,
    val names: List<String>
)

val srcNameMap: Map<String, List<String>> = mapOf(
    "181007069930" to listOf("Pallabi Dutta"),
    "181007069855" to listOf("Kakumoni Kalita"),
    "181007003317" to listOf("Minalee Saikia", "Junmoni Saikia", "Richa Saikia"),
    "181007069934" to listOf("Bhanimai Saikia", "Jyoti Kamal Saikia"),
    "181003575614" to listOf("Makan Kalita", "Haren Kalita", "Munu Kolita"),
    "181007071585" to listOf("Dimple Nath", "Archana Nath", "Debajit Nath", "Madhabi Nath"),
    "181003575598" to listOf(
        "Pinki Dutta Saikia",
        "Monuj Kumar Saikia",
        "Mon Mayur Saikia",
        "Mridupran Saikia"
    ),
    "181007069874" to listOf("Rajumoni Borthakur Saikia"),
    "181007069879" to listOf("Rashmi Rekha Bora Saikia"),
    "181007071632" to listOf("Janumai Saikia", "Jugal Ch Saikia", "Nisha Saikia", "Niha Saikia"),
    "181003575602" to listOf("Jahira Begum", "Hafijuddin Ahmed", "Lutfa Begum"),
    "181003754063" to listOf("Arfin Ara Ahmed", "Arif Ahmed"),
    "181007003284" to listOf("Anima Saikia", "Jitumoni Saikia"),
    "181003575576" to listOf("Tulu Bora", "Atul Bora", "Krishna Bora"),
    "181007069802" to listOf("Binita Saikia"),
    "181003575583" to listOf("Mamoni Bora", "Pronob Bora", "Biren Bora"),
    "181003575569" to listOf("Rehana Begum", "Rijwan Sahil"),
    "181003575562" to listOf("Alina Begum", "Nurul Islam", "Imtaz Islam"),
    "181007071598" to listOf("Ritumoni Saikia"),
    "181003575590" to listOf("Halima Begum", "Ikramuddin Ahmed", "Sahid Ahmed", "Nurjahan Begum"),
    "181003737164" to listOf("Minubara Hoque", "Tafajul Hoque", "Suweb Akhter"),
    "181003754086" to listOf(
        "Mamina Begum",
        "Jahad Ali Ahmed",
        "Amin Ullah Khonikor",
        "Amir Ullah Khanikar"
    ),
    "181007225014" to listOf("Kobita Bora", "Nripen Bora"),
    "181003575596" to listOf("Jenifa Begum", "Md Sofikul Islam", "Nahid Islam"),
    "181007988995" to listOf(
        "Dipali Kalita",
        "Jogeswar Kalita",
        "Porismita Kolita",
        "Pranjit Kalita"
    ),
    "181007992026" to listOf("Rupa Dutta", "Bipin Dutta", "Subrat Dutta"),
    "181003575607" to listOf("Runu Dutta", "Mitali Dutta", "Rupak Dutta"),
    "181007069932" to listOf("Dipsikha Borah", "Pranab Kalita"),
    "181003776734" to listOf("Savitri Bora"),
    "181006994839" to listOf("Rekha Mahanta Goswami", "Deepak Mahanta", "Nayanmoni Mahanta"),
    "181003575561" to listOf(
        "Runu Saikia",
        "Rajib Saikia",
        "Babli Saikia",
        "Rupjyoti Saikia",
        "Rupom Saikia"
    ),
    "181003575601" to listOf("Runu Devi", "Jonali Devi", "Amar Sarma", "Biman Sharma"),
    "181007069964" to listOf("Bhupali Dutta Bora", "Dikhita Bora"),
    "181003754872" to listOf("Puspa Kalita", "Nokul Kalita", "Pragyan Kalita"),
    "181003575568" to listOf(
        "Runu Bora",
        "Horen Bora",
        "Nabajit Bora",
        "Pronoti Bora",
        "Rupjyoti Bora"
    ),
    "181003575605" to listOf("Monjula Kalita", "Ratul Kalita", "Akan Kalita", "Bishnupraya Kolita"),
    "181003575594" to listOf(
        "Phula Borah",
        "Mohan Bora",
        "Lipika Bora",
        "Madhu Bora",
        "Rupika Bora"
    ),
    "181003575591" to listOf("Sahida Begum", "Rofik Ali", "Monuwara Begum", "Musadik Rohman"),
    "181003575563" to listOf(
        "Aruna Borah",
        "Mrinali Chutia",
        "Seema Moni Chutia",
        "Sondhar Chutia"
    ),
    "181007260395" to listOf(
        "Sahana Begum",
        "Zehirul Hussain",
        "Kazimul Hussain",
        "Khalid Hussain"
    ),
    "181007238962" to listOf("Rani Bora", "Gitashri Bora"),
    "181003575588" to listOf("Rupeshwari Bora", "Kesab Bora", "Dipen Bara"),
    "181007156774" to listOf("Kolpana Bora"),
    "181003575586" to listOf("Sunumai Dutta", "Bubu Bora", "Rekhamoni Dutta Saikia"),
    "181003575609" to listOf(
        "Dalimi Kalita",
        "Nripen Chandra Kalita",
        "Amiya Hazarika Kalita",
        "Animesh Kalita"
    ),
    "181007226275" to listOf("Simi Kolita"),
    "181003753977" to listOf("Runjun Saikia", "Sushil Saikia", "Arindom Saikia"),
    "181003741370" to listOf("Mitali Kalita", "Nitul Kalita", "Bedanta Kalita", "Momi Kalita"),
    "181007069859" to listOf("Porinita Bora"),
    "181003575578" to listOf("Basanti Bora", "Prafulla Bora", "Bhonimai Bora", "Mridupawan Bora"),
    "181003754121" to listOf("Bharati Nayak", "Maina Nayak", "Niha Nayak"),
    "181007238846" to listOf("Nibenita Dutta"),
    "181007238651" to listOf("Maina Dutta"),
    "181003575566" to listOf("Bimali Dutta", "Ranjan Dutta", "Debajani Dutta"),
    "181007069840" to listOf("Bobita Bora"),
    "181003576029" to listOf("Pallabika Sarmah", "Ajoy Sharma", "Samudra Subham Bharadwaz"),
    "181003575606" to listOf("Runumi Bora", "Partha Protim Bora", "Polash Protim Bora"),
    "181003575595" to listOf("Kamala Kalita", "Biren Kalita", "Asis Kalita", "Arshish Kalita"),
    "181003737157" to listOf("Jahida Khatun", "Sajid Ali", "Rehena Akhtar", "Afruza Akhtar"),
    "181007515806" to listOf("Deepsikha Gayan", "Ranjan Dutta"),
    "181003754059" to listOf(
        "Dipamoni Borgohain", "Priyanuj Kalita", "Jiten Kalita", "Lahiram Kolita", "Anandi Kalita",
        "Dibyanuj Kalita"
    ),
    "181003576035" to listOf(
        "Minu Bora",
        "Romen Borah",
        "Sonmoni Bora",
        "Jadu Borah",
        "Manoj Borah",
        "Rimjhim Borah"
    ),
    "181007063168" to listOf("Ayusmita Bora"),
    "181003576032" to listOf(
        "Dipali Saikia", "Ghan Saikia", "Pranjal Saikia", "Bikash Saikia", "Prakash Saikia",
        "Ritumoni Saikia"
    ),
    "181003575613" to listOf("Hasina Begum", "Asad Ahmed", "Piyar Ahmed"),
    "181003575608" to listOf("Gitali Saikia", "Nobin Ch Borah", "Deepjyoti Bora"),
    "181003575612" to listOf("Ruksena Begum", "Raja Afzal Begg", "Biki Begg"),
    "181003575559" to listOf(
        "Junmoni Saikia Borah",
        "Prodip Kumar Borah",
        "Pronami Borah",
        "Priyakshi Borah"
    ),
    "181003575592" to listOf("Joyada Bora", "Babu Bora", "Ritumoni Saikia Borah"),
    "181003753947" to listOf("Charu Kalita", "Pobitra Kalita", "Akash Kolita", "Pubali Kalita"),
    "181003575565" to listOf("Paharita Devi", "Raju Sarmah", "Sopun Jyoti Sarmah"),
    "181003575567" to listOf("Rekha Mahanta", "Bijoy Mahanta", "Bornali Mahanta", "Tunu Mahanta"),
    "181007069865" to listOf("Junmoni Das Bora", "Ronjit Bora"),
    "181007069894" to listOf("Sawpnali Bora"),
    "181007063179" to listOf("Musfika Sultana", "Imlina Sultana", "Musadique Ali"),
    "181003575573" to listOf("Ranu Bora", "Fedela Bora", "Pompi Bora", "Sima Bora", "Bebi Bora"),
    "181003585416" to listOf("Rupa Dutta", "Hironya Kr Dutta", "Gayatree Dutta"),
    "181003754842" to listOf("Dipa Bora", "Atul Bora", "Gitali Bora"),
    "181003575584" to listOf("Padumi Bora", "Ganesh Bora"),
    "181003575574" to listOf("Ealija Begum", "Sumi Begum"),
    "181003575597" to listOf("Rekhamoni Bora", "Bhola Bora", "Baby Moni Borah", "Parul Borah"),
    "181003575577" to listOf("Bulu Bora", "Pradip Bora", "Koushik Bora"),
    "181003575593" to listOf("Munmi Lakharu Bora", "Rajen Bora", "Amrit Bora"),
    "181003575564" to listOf("Tutumoni Bora", "Basobi Bora", "Bijan Bora"),
    "181003576033" to listOf(
        "Renu Khound",
        "Arbendra Khound",
        "Madhusmita Khound",
        "Mridusmita Khound"
    ),
    "181003575572" to listOf("Lilimai Bora", "Jiten Bora", "Binu Bora", "Chinmoyee Bora"),
    "181007238801" to listOf("Junmoni Dutta", "Abhinab Dutta"),
    "181003576034" to listOf(
        "Bhanu Dutta", "Rangai Dutta", "Dulal Dutta", "Ranjit Dutta", "Pinku Dutta", "Monjit Dutta",
        "Babul Dutta"
    ),
    "181003575599" to listOf("Pali Gayan", "Manik Gayan"),
    "181003575600" to listOf("Ranjana Kalita", "Upen Kalita", "Sushmita Kolita"),
    "181003575571" to listOf("Minakhi Bora", "Samiran Bora", "Sanju Bora"),
    "181003776537" to listOf("Pranab Jyoti Kalita", "Manob Jyoti Kalita", "Nimamoni Kalita"),
    "181003575587" to listOf("Khogeswari Bora", "Lakhiram Bora"),
    "181008133250" to listOf("Sanjib Sarmah"),
    "181008133267" to listOf("Lily Dutta"),
    "181008133352" to listOf("Makan Mahanta", "Dhoronidhar Mahanta", "Mridupawan Mahanta"),
    "181008156030" to listOf("Anima Bora", "Rohit Borah"),
    "181008229209" to listOf("Reena Saikia", "Jadu Moni Saikia"),
    "181008229469" to listOf("Rupjyoti Hazarika Saikia", "Angkur Saikia", "Renu Rani Dutta"),
    "181008269230" to listOf("Rani Neog", "Soundajya Saikia", "Baishnavi Saikia"),
    "181008288419" to listOf("Podumi Kalita", "Ritupon Kolita", "Ripon Kalita"),
    "181008288423" to listOf("Bijoya Dutta", "Annamitra Kolita"),
    "181008288425" to listOf("Arati Bhagowaty"),
    "181008288430" to listOf("Rina Dutta"),
    "181008288443" to listOf("Dipika Borah", "Pranab Krishna Bora"),

    )
