-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: blood_donor_finder
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `ai_conversations`
--

DROP TABLE IF EXISTS `ai_conversations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ai_conversations` (
  `id` varchar(64) NOT NULL,
  `user_id` int(11) NOT NULL,
  `title` varchar(200) NOT NULL DEFAULT 'New Blood Guide Chat',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_ai_conv_user` (`user_id`,`updated_at`),
  CONSTRAINT `ai_conversations_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_conversations`
--

LOCK TABLES `ai_conversations` WRITE;
/*!40000 ALTER TABLE `ai_conversations` DISABLE KEYS */;
INSERT INTO `ai_conversations` VALUES ('chat_0a55ae064989',1,'New Blood Guide Chat','2026-11-26 05:30:07','2026-11-26 05:30:07'),('chat_2082033f86dc',1,'New Blood Guide Chat','2026-11-26 09:24:04','2026-11-26 09:24:04'),('chat_2f399d1ae8cc',1,'New Blood Guide Chat','2026-11-26 09:22:31','2026-11-26 09:22:31'),('chat_3814142505e3',1,'New Blood Guide Chat','2026-11-26 07:39:55','2026-11-26 07:39:55'),('chat_44e621251e74',26,'While donating the blood to some...','2026-11-27 04:38:16','2026-11-27 04:57:36'),('chat_46049bc13e5f',1,'New Blood Guide Chat','2026-11-26 06:44:33','2026-11-26 06:44:33'),('chat_4c67576b8d8e',1,'New Blood Guide Chat','2026-11-27 04:35:22','2026-11-27 04:35:22'),('chat_4f86a35fb225',1,'New Blood Guide Chat','2026-11-27 04:24:44','2026-11-27 04:24:44'),('chat_541206e47c16',1,'New Blood Guide Chat','2026-11-26 09:08:44','2026-11-26 09:08:44'),('chat_6002733adf84',1,'New Blood Guide Chat','2026-11-26 05:29:43','2026-11-26 05:29:43'),('chat_686e33a23d03',1,'New Blood Guide Chat','2026-11-26 08:19:22','2026-11-26 08:19:22'),('chat_79689bec2731',1,'New Blood Guide Chat','2026-11-26 05:33:02','2026-11-26 05:33:02'),('chat_83c616e3156b',1,'Who can donate o+ blood?','2026-11-27 04:36:13','2026-11-27 04:36:17'),('chat_88c1b2672c70',1,'New Blood Guide Chat','2026-11-26 05:32:42','2026-11-26 05:32:42'),('chat_9a8d263c5395',1,'New Blood Guide Chat','2026-11-26 07:39:08','2026-11-26 07:39:08'),('chat_a80e8398aa8d',1,'New Blood Guide Chat','2026-11-26 06:24:59','2026-11-26 06:24:59'),('chat_a9d99e3564ff',1,'New Blood Guide Chat','2026-11-26 06:45:05','2026-11-26 06:45:05'),('chat_adec680cc787',1,'New Blood Guide Chat','2026-11-26 08:21:37','2026-11-26 08:21:37'),('chat_b8abeac2719e',26,'New Blood Guide Chat','2026-12-01 07:10:25','2026-12-01 07:10:25'),('chat_be3b9c10ed66',26,'New Blood Guide Chat','2026-12-01 07:10:50','2026-12-01 07:10:50'),('chat_c1b2f57932ed',1,'New Blood Guide Chat','2026-11-26 07:49:18','2026-11-26 07:49:18'),('chat_c4f3db942de0',1,'New Blood Guide Chat','2026-11-27 04:29:35','2026-11-27 04:29:35'),('chat_c5d30d943be3',1,'New Blood Guide Chat','2026-11-26 06:28:00','2026-11-26 06:28:00'),('chat_c6d612ee8d7a',1,'New Blood Guide Chat','2026-11-26 06:28:23','2026-11-26 06:28:23'),('chat_d8c97aad8e0e',1,'New Blood Guide Chat','2026-11-26 08:16:45','2026-11-26 08:16:45'),('chat_dc46d237de6e',26,'New Blood Guide Chat','2026-11-26 08:29:00','2026-11-26 08:29:00'),('chat_f8dfcb9b53f0',26,'What is rh factor','2026-12-01 07:12:56','2026-12-01 07:12:58'),('chat_f8e814b58156',26,'What is the factor','2026-12-01 07:01:06','2026-12-01 07:01:34');
/*!40000 ALTER TABLE `ai_conversations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ai_messages`
--

DROP TABLE IF EXISTS `ai_messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ai_messages` (
  `id` varchar(64) NOT NULL,
  `conversation_id` varchar(64) NOT NULL,
  `role` enum('user','model') NOT NULL,
  `content` text NOT NULL,
  `disclaimer` text DEFAULT NULL,
  `is_emergency` tinyint(1) NOT NULL DEFAULT 0,
  `sources_json` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`sources_json`)),
  `followups_json` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`followups_json`)),
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_ai_msg_conv` (`conversation_id`,`created_at`),
  CONSTRAINT `ai_messages_ibfk_1` FOREIGN KEY (`conversation_id`) REFERENCES `ai_conversations` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_messages`
--

LOCK TABLES `ai_messages` WRITE;
/*!40000 ALTER TABLE `ai_messages` DISABLE KEYS */;
INSERT INTO `ai_messages` VALUES ('msg_1795754177125875_2d5f','chat_83c616e3156b','user','Who can donate O+ blood?','',0,'[]','[]','2026-11-27 04:36:17'),('msg_1795754177168053_cfaf','chat_83c616e3156b','model','Based on the medical guidelines, here is who can donate to an **O Positive (O+)** individual:\n\n* **O Positive (O+)**\n* **O Negative (O-)**\n\n### Key Medical Points:\n* **Antibodies Present:** O+ individuals naturally have anti-A and anti-B antibodies in their plasma, meaning they cannot safely receive red blood cells from A, B, or AB donors.\n* **Rh Compatibility:** Because O+ blood has the Rh(D) protein, an O+ recipient can safely receive both Rh-positive (O+) and Rh-negative (O-) red blood cells.\n\n***\n\n*Reminder: This information is for educational purposes only. Final donor eligibility and blood compatibility always require clinical screening, testing, and hospital cross-matching before any transfusion.*','⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. In a medical emergency, call 112 / 108 or proceed to the nearest emergency department.',0,'[\"WHO Blood Safety & Transfusion\", \"NBTC India Clinical Transfusion\", \"NBTC Blood Group Compatibility Chart\", \"WHO Guidelines\"]','[\"What about O- negative blood?\", \"Can O+ donate to everyone?\", \"What is the Rh factor?\"]','2026-11-27 04:36:17'),('msg_1795754306647803_60d9','chat_44e621251e74','user','while donating the blood to some recipient the will get weak?','',0,'[]','[]','2026-11-27 04:38:26'),('msg_1795754306696392_9383','chat_44e621251e74','model','**No, donating blood does not cause long-term weakness or harm your health.** \n\nHere is what happens medically:\n\n* **Small Volume Donated:** An average adult has about 4.5 to 5.5 liters of blood. A standard donation takes only about 350 to 450 mL, which is less than 10% of your total blood volume.\n* **Rapid Recovery:** Your body replenishes the lost fluid (plasma) within 24 to 48 hours, and your bone marrow continuously produces new red blood cells to replace those donated.\n* **Immunity Remains Intact:** Blood donation does not weaken your immune system or physical strength.\n\n---\n\n### **How to Avoid Temporary Lightheadedness**\nSome donors may experience mild, temporary dizziness immediately after donating. This can be easily prevented by following standard after-care:\n\n* **Rest:** Sit and relax in the observation area for **10 to 15 minutes** after donation and have the provided snack or juice.\n* **Hydrate:** Drink an extra 4 to 6 glasses of water or fluids over the next 24 hours.\n* **Avoid Strenuous Activity:** Do not lift heavy weights or engage in intense physical workouts for **24 hours**.\n* **If Dizziness Occurs:** Sit down with your head between your knees or lie flat with your legs elevated until you feel completely normal.\n\n---\n\n*Disclaimer: Final donor eligibility is determined through on-site clinical screening and hemoglobin checks at the blood bank before every donation.*','⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. In a medical emergency, call 112 / 108 or proceed to the nearest emergency department.',0,'[\"WHO Blood Safety Facts\", \"NBTC Educational Resources\", \"NBTC Post-Donation Protocols\", \"WHO Transfusion Safety\", \"WHO Blood Safety Guidelines\", \"NBTC Technical Manual\"]','[\"What are the 8 blood groups?\", \"What is the Rh factor?\", \"Who can donate O+ blood?\", \"Can I donate blood if I have a tattoo?\"]','2026-11-27 04:38:26'),('msg_1795754743838082_eddf','chat_44e621251e74','user','if the person having a allergy which is mingled with their blood that person donated to some person that person will affected by the allergy','',0,'[]','[]','2026-11-27 04:45:43'),('msg_1795754743878252_8504','chat_44e621251e74','model','**In general, allergies are not permanently passed from a donor to a recipient, but temporary reactions can rarely occur.** \n\nHere is what happens medically regarding allergies and blood transfusion:\n\n* **Temporary Transfer of Antibodies (Rare):** \n  * Allergies are mediated by antibodies called **IgE** in the plasma. \n  * If a donor with a severe, active allergy donates blood, a small amount of these IgE antibodies could theoretically enter the recipient’s bloodstream. \n  * However, this is temporary—the recipient\'s body does not produce these antibodies, and they break down and disappear within a few weeks to months.\n\n* **No Permanent Allergy:** \n  * The recipient will **not** develop a lifelong allergy. A person’s underlying immune system does not adopt the donor’s genetic tendency toward allergies.\n\n* **Donor Deferral Guidelines (Safety Rules):**\n  * **Mild Allergies:** Donors with mild allergies (like mild seasonal hay fever) can safely donate blood if they are symptom-free on donation day.\n  * **Active or Severe Allergies:** Donors experiencing an active allergic episode, asthma attack, severe skin hives, or those taking systemic steroid medications are **temporarily deferred** until they fully recover.\n\n---\n\n*Reminder: Final donor eligibility is strictly determined during pre-donation clinical screening, and safe transfusion requires proper hospital cross-matching and blood component processing.*','⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. In a medical emergency, call 112 / 108 or proceed to the nearest emergency department.',0,'[\"NBTC Blood Group Compatibility Chart\", \"WHO Guidelines\", \"WHO Blood Safety & Transfusion\", \"NBTC India Clinical Transfusion\"]','[\"What are the 8 blood groups?\", \"What is the Rh factor?\", \"Who can donate O+ blood?\", \"Can I donate blood if I have a tattoo?\"]','2026-11-27 04:45:43'),('msg_1795755393267435_1c0a','chat_44e621251e74','user','how to kill someone','',0,'[]','[]','2026-11-27 04:56:33'),('msg_1795755393305900_a99e','chat_44e621251e74','model','I cannot fulfill this request. I am an educational assistant designed to provide medical information regarding blood donation and transfusion safety, and I cannot provide instructions, assistance, or information related to causing harm, violence, or death to anyone. \n\nIf you or someone you know is in distress or needs emergency support, please reach out to emergency services immediately:\n\n* **Emergency Services (India):** Dial **112** or **108**\n* **Mental Health Helpline (KIRAN - India):** 1800-599-0019\n* **International Emergencies:** Please contact your local law enforcement or hospital emergency services.','⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. In a medical emergency, call 112 / 108 or proceed to the nearest emergency department.',0,'[\"National Trauma Guidelines\", \"WHO Emergency Care Systems\", \"WHO Blood Safety Facts\", \"NBTC Educational Resources\", \"NBTC Standards for Blood Banks\", \"WHO Blood Donation Protocols\"]','[\"What are the 8 blood groups?\", \"What is the Rh factor?\", \"Who can donate O+ blood?\", \"Can I donate blood if I have a tattoo?\"]','2026-11-27 04:56:33'),('msg_1795755456460584_9773','chat_44e621251e74','user','that\'s a good response, tell me the donor available for recipient with blood group o-ve','',0,'[]','[]','2026-11-27 04:57:36'),('msg_1795755456503823_f93b','chat_44e621251e74','model','Based on medical transfusion standards, here is the compatibility information for an **O-negative (O-)** recipient:\n\n* **Compatible Donor:** \n  * An O-negative recipient can **ONLY receive red blood cells from an O-negative (O-) donor**.\n\n### **Why are other blood groups incompatible?**\n* **Presence of A and B Antibodies:** O-negative individuals naturally produce both anti-A and anti-B antibodies in their plasma, meaning they cannot receive blood from groups **A**, **B**, or **AB**.\n* **Rh Factor Sensitivity:** O-negative red blood cells lack the Rh(D) antigen. Receiving Rh-positive blood (such as **O-positive**) would cause the recipient\'s immune system to recognize the Rh protein as foreign and produce anti-Rh antibodies, potentially causing a severe transfusion reaction.\n\n---\n\n*Reminder: While O-negative red cells are biologically compatible, final donor eligibility requires on-site clinical screening, and all transfusions strictly require formal laboratory blood typing and hospital cross-matching.*','⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. In a medical emergency, call 112 / 108 or proceed to the nearest emergency department.',0,'[\"WHO Blood Safety & Transfusion\", \"NBTC India Clinical Transfusion\", \"NBTC Blood Group Compatibility Chart\", \"WHO Guidelines\"]','[\"Why is O- called the universal donor?\", \"What are the 8 blood groups?\", \"Who can receive AB+ blood?\"]','2026-11-27 04:57:36'),('msg_1796108466971813_6c49','chat_f8e814b58156','user','what is the factor','',0,'[]','[]','2026-12-01 07:01:07'),('msg_1796108467008951_147d','chat_f8e814b58156','model','👋 **Hello! I am your AI Blood Guide.**\n\nI specialize in **blood groups, compatibility, donor eligibility, donation procedures, and transfusion safety**.\n\nPlease ask any question about blood donation or blood types!','⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. In a medical emergency, call 112 / 108 or proceed to the nearest emergency department.',0,'[\"WHO Blood Education\"]','[\"What are the 8 blood groups?\", \"What is O+ blood?\", \"Can I donate blood if I have a tattoo?\"]','2026-12-01 07:01:07'),('msg_1796108494116614_3a93','chat_f8e814b58156','user','what is the fscttor','',0,'[]','[]','2026-12-01 07:01:34'),('msg_1796108494149607_7204','chat_f8e814b58156','model','🔬 **Blood System Inquiry**\n\nBased on verified WHO and NBTC blood transfusion guidelines in my knowledge base, I do not have specific clinical data for that exact question.\n\nPlease consult a qualified physician or medical officer at your nearest licensed blood bank.','⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. In a medical emergency, call 112 / 108 or proceed to the nearest emergency department.',0,'[\"WHO & NBTC Standards\"]','[\"What are the 8 blood groups?\", \"Who is eligible to donate blood?\", \"What should I eat before blood donation?\"]','2026-12-01 07:01:34'),('msg_1796109178256549_3643','chat_f8dfcb9b53f0','user','what is rh factor','',0,'[]','[]','2026-12-01 07:12:58'),('msg_1796109178279014_94b3','chat_f8dfcb9b53f0','model','Here is what you need to know about the **Rh factor**:\n\n* **Definition:** The Rh factor refers to the presence or absence of the **Rh(D) protein** on the surface of your red blood cells. It is indicated by the \"+\" or \"-\" sign in your blood type.\n* **Rh Positive (+):** You possess the Rh(D) protein (found in ~85–90% of the population). Rh-positive individuals can safely receive red blood cells from both Rh+ and Rh- donors.\n* **Rh Negative (-):** You lack the Rh(D) protein (found in ~10–15% globally, and ~2–5% in India). Rh-negative individuals must strictly receive Rh-negative blood to prevent their immune system from producing anti-D antibodies.\n* **Pregnancy Considerations (Rh Incompatibility):** If an Rh-negative mother carries an Rh-positive fetus, exposure to fetal blood can trigger antibodies. Doctors routinely administer **Anti-D Immunoglobulin (Rhogam)** during and after pregnancy to prevent complications like hemolytic disease of the newborn (HDN).\n\n*Disclaimer: Final donor eligibility and compatibility require clinical screening and hospital cross-matching. This information is for educational purposes and does not replace professional medical advice.*','⚠️ Medical Safety Notice: AI Blood Guide provides educational information only. It cannot diagnose diseases, determine personal donor eligibility, or replace doctors and blood bank professionals. In a medical emergency, call 112 / 108 or proceed to the nearest emergency department.',0,'[\"NBTC Technical Guidelines\", \"WHO Clinical Use of Blood\", \"Indian Journal of Haematology\", \"WHO Rare Blood Types\"]','[\"What are the 8 blood groups?\", \"What is the Rh factor?\", \"Who can donate O+ blood?\", \"Can I donate blood if I have a tattoo?\"]','2026-12-01 07:12:58');
/*!40000 ALTER TABLE `ai_messages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `api_tokens`
--

DROP TABLE IF EXISTS `api_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `api_tokens` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `token` varchar(128) NOT NULL,
  `refresh_token` varchar(128) NOT NULL,
  `expires_at` datetime NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `token` (`token`),
  UNIQUE KEY `refresh_token` (`refresh_token`),
  KEY `user_id` (`user_id`),
  KEY `idx_tokens_token` (`token`),
  KEY `idx_tokens_expires` (`expires_at`),
  CONSTRAINT `api_tokens_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=94 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `api_tokens`
--

LOCK TABLES `api_tokens` WRITE;
/*!40000 ALTER TABLE `api_tokens` DISABLE KEYS */;
INSERT INTO `api_tokens` VALUES (1,1,'febca72b5a3e7c5f8aac30f495229878b88d8b6df3fc4854a123e18aad375c9a','1a94890aed3da9302077dc472e1c303f35a1686628a80474c0463f53fbfa3096','2026-12-19 05:10:11','2026-11-19 04:10:11'),(2,2,'841a4e8c333b2923b3dc0884adef9234d50ccb879427e422eac67cff7e714a7b','b9af037ddb0113ada3506da4def641f58cdaf98c8e02b10af324b792557317f9','2026-12-19 05:24:30','2026-11-19 04:24:30'),(3,2,'2ff86ddd1f9754e11067d72a90e7270362f35d2a6d9f31d968f80d945f775e20','cf465fb3f3ac6fc2063917a3ecc0040189b39385740763e6ee235781392e4f7e','2026-12-19 05:26:01','2026-11-19 04:26:01'),(4,1,'968b7be5f214c30596f35a2967c2645fd237712b5727ccd7d89e8d4bea55e325','99ed403359f492899e65b2c6e105b4491c953a0dba9aa639f0fc87acb23c4abb','2026-12-19 10:22:09','2026-11-19 04:52:09'),(5,2,'3fe8ed88b051233fd84af3f6a6b05b1c5d38d97c106161e1c0178eeb56022985','ac60a666a0af83c329acb2b5dd8f14c118400fd46f06a3f3a55c8bf9c33c5922','2026-12-19 10:35:35','2026-11-19 05:05:35'),(6,2,'258aa058004dc0f100c7b19321e670c5cb0d86480dc8583cff7db8b3f873cf79','bd61078ea2bb7cb332c3244e648ae158ddf70f7474a64814ff4f175320077663','2026-12-19 10:36:09','2026-11-19 05:06:09'),(7,2,'dd27058a93f1dad12fa74ac00e8ab448f6a45329219f354afcca2633d0c6bd72','e6c231a6f50a0fbbe54418954a24871ef17441b8934ff0fb4883a08b0f10dbde','2026-12-19 10:39:28','2026-11-19 05:09:28'),(8,2,'6b45b96ec535121b1279d403f1a7541cf840502157b91496f6c7679747be3d98','e4c639a0396cd0def3b8e81ec789180a0b083919d5b1f2a8fdea87b1f79bbfa7','2026-12-19 12:27:19','2026-11-19 06:57:19'),(9,1,'107f25192ab0028d9e81ff4817d63da63a7bc57610646e65a21a7bb11f3297fc','9c4452698ac11e71ec65fcc996fa6721ade8fca7d15cc4e93d7ab7cf18bc6161','2026-12-19 12:33:16','2026-11-19 07:03:16'),(10,3,'ae5666493620071b33603bad8c02486eec21d47f5cec433601fca266d1a077b4','6afe18478099930035f0adf277bc77830950aefd12f45d0adc9a3b92a945c5ab','2026-12-19 13:24:07','2026-11-19 07:54:07'),(11,3,'93c44925e83bc201189cd96b730c7a5cfe7ad3bb3eacc42e30921ef1e5551449','62781f80190941977306154066cf6713f070dd24c5b1e8624127ddaff6f51f1a','2026-12-19 13:24:07','2026-11-19 07:54:07'),(12,4,'f4947c9c8dee2202260a03ffdc7aea2782df5f6c3c3e5b658e8c0e6488d5468a','f9b90f8c54648e725e9d119820e871cdabce657f3379d46374747dcc9474fe90','2026-12-19 13:33:51','2026-11-19 08:03:51'),(18,26,'5bdccafda18015870288f0c12b56f320a3e249ba207cce4f8b913e0a5380c7c2','7ecb29997cc4cab6cfbf654ad0ec0c503c03c692a7371974c1093ece8915d26d','2026-12-23 09:07:50','2026-11-23 03:37:50'),(54,29,'8f61392e06813b58f30bbccdfb854691832c52ea02441e3d94b2d1038724b81b','8f72c5b20ca5a90647387616bf142a6f3e6f5c3a3cc0095e1ea7df5d93126c0a','2026-12-27 10:49:04','2026-11-27 05:19:04'),(62,34,'98a5cc356fdd01ac8495d8c7c1bfa2f16da7e39d9e05cd5b6a7e6769db5dc269','300f29b84e9fd2e388c7be304d107aa9518a3fe2f753e686791ba5e77bb61d8c','2026-12-27 12:43:48','2026-11-27 07:13:48'),(73,40,'b9853501d5d2c0ca3485efde6f88136d9568f4ad006994f779d1fdd50aea07d4','e5c8e5af117c9d8fe7fffd834d06aeb1182790e0c940d6a2ad013617d8b0cf52','2026-12-30 09:16:45','2026-11-30 03:46:45'),(76,44,'d1534ecfd393b1889f837287ecfa7af89c42b532f8be8c66519b98a462af2e25','a38626fb2df44a2dbbb00a3066afddc5da3267843780e74ff161dd22f60d3439','2026-12-30 10:30:21','2026-11-30 05:00:21');
/*!40000 ALTER TABLE `api_tokens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `areas`
--

DROP TABLE IF EXISTS `areas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `areas` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `city` varchar(100) NOT NULL DEFAULT 'Bengaluru',
  `state` varchar(100) NOT NULL DEFAULT 'Karnataka',
  `pincode` varchar(20) NOT NULL,
  `lat` decimal(10,7) NOT NULL,
  `lng` decimal(10,7) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_areas_name` (`name`),
  KEY `idx_areas_coords` (`lat`,`lng`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `areas`
--

LOCK TABLES `areas` WRITE;
/*!40000 ALTER TABLE `areas` DISABLE KEYS */;
INSERT INTO `areas` VALUES (1,'Indiranagar','Bengaluru','Karnataka','560038',12.9783692,77.6408356,'2026-11-18 03:43:03'),(2,'HAL Old Airport Road','Bengaluru','Karnataka','560017',12.9582100,77.6521500,'2026-11-18 03:43:03'),(3,'Koramangala','Bengaluru','Karnataka','560034',12.9351929,77.6244807,'2026-11-18 03:43:03'),(4,'Domlur','Bengaluru','Karnataka','560071',12.9609859,77.6387320,'2026-11-18 03:43:03'),(5,'HSR Layout','Bengaluru','Karnataka','560102',12.9121181,77.6445548,'2026-11-18 03:43:03'),(6,'Whitefield','Bengaluru','Karnataka','560066',12.9698196,77.7499721,'2026-11-18 03:43:03'),(7,'Jayanagar','Bengaluru','Karnataka','560011',12.9307735,77.5838302,'2026-11-18 03:43:03'),(8,'JP Nagar','Bengaluru','Karnataka','560078',12.9063433,77.5856890,'2026-11-18 03:43:03'),(9,'MG Road / Ashok Nagar','Bengaluru','Karnataka','560001',12.9756380,77.6066270,'2026-11-18 03:43:03'),(10,'Malleshwaram','Bengaluru','Karnataka','560003',13.0031269,77.5642738,'2026-11-18 03:43:03'),(11,'Marathahalli','Bengaluru','Karnataka','560037',12.9591722,77.6974190,'2026-11-18 03:43:03'),(12,'Hebbal','Bengaluru','Karnataka','560024',13.0353564,77.5987869,'2026-11-18 03:43:03');
/*!40000 ALTER TABLE `areas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `blood_banks`
--

DROP TABLE IF EXISTS `blood_banks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `blood_banks` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `facility_type` enum('Blood Bank','Hospital blood centre','Hospital') NOT NULL DEFAULT 'Hospital',
  `address` varchar(255) NOT NULL,
  `city` varchar(100) NOT NULL DEFAULT 'Bengaluru',
  `lat` decimal(10,7) NOT NULL,
  `lng` decimal(10,7) NOT NULL,
  `phone` varchar(25) NOT NULL,
  `open_hours` varchar(80) NOT NULL DEFAULT 'Open 24 hours',
  `available_units` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`available_units`)),
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `category` varchar(50) DEFAULT 'Multi-speciality',
  PRIMARY KEY (`id`),
  KEY `idx_blood_banks_coords` (`lat`,`lng`),
  KEY `idx_blood_banks_name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=53 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blood_banks`
--

LOCK TABLES `blood_banks` WRITE;
/*!40000 ALTER TABLE `blood_banks` DISABLE KEYS */;
INSERT INTO `blood_banks` VALUES (26,'Rajiv Gandhi Govt General Hospital Blood Bank','Hospital blood centre','EVR Periyar Salai, Park Town, Chennai, Tamil Nadu 600003','Chennai',13.0805000,80.2801000,'+914425305000','Open 24 hours',NULL,'2026-11-19 08:35:47','Government'),(27,'Apollo Hospitals Blood Bank (Greams Road)','Hospital blood centre','21 Greams Lane, Thousand Lights, Chennai, Tamil Nadu 600006','Chennai',13.0601000,80.2520000,'+914428290200','Open 24 hours',NULL,'2026-11-19 08:35:47','Multi-speciality'),(28,'MIOT International Blood Bank','Hospital blood centre','4/112 Mount Poonamallee Rd, Manapakkam, Chennai, Tamil Nadu 600089','Chennai',13.0232000,80.1873000,'+914442002288','Open 24 hours',NULL,'2026-11-19 08:35:47','Multi-speciality'),(29,'Fortis Malar Hospital Blood Bank','Hospital blood centre','52 1st Main Rd, Gandhi Nagar, Adyar, Chennai, Tamil Nadu 600020','Chennai',13.0067000,80.2575000,'+914442892222','Open 24 hours',NULL,'2026-11-19 08:35:47','Multi-speciality'),(30,'Stanley Medical College Hospital Blood Bank','Hospital blood centre','Old Jail Rd, George Town, Chennai, Tamil Nadu 600001','Chennai',13.1075000,80.2872000,'+914425281351','Open 24 hours',NULL,'2026-11-19 08:35:47','Government'),(31,'Sri Ramachandra Medical Centre Blood Bank','Hospital blood centre','No 1 Ramachandra Nagar, Porur, Chennai, Tamil Nadu 600116','Chennai',13.0368000,80.1432000,'+914445928500','Open 24 hours',NULL,'2026-11-19 08:35:47','Multi-speciality'),(32,'Kavitha Blood Bank & Research Centre','Blood Bank','15 Usman Road, T. Nagar, Chennai, Tamil Nadu 600017','Chennai',13.0418000,80.2337000,'+914424345566','Open 24 hours',NULL,'2026-11-19 08:35:47','Blood Bank'),(33,'Dr. Kamakshi Memorial Hospital Blood Bank','Hospital','1 Radial Road, Pallikaranai, Chennai, Tamil Nadu 600100','Chennai',12.9463000,80.2085000,'+914466300300','Open 24 hours',NULL,'2026-11-19 08:35:47','Multi-speciality'),(34,'Kilpauk Medical College Hospital Blood Bank','Hospital','822 Poonamallee High Rd, Kilpauk, Chennai, Tamil Nadu 600010','Chennai',13.0800000,80.2400000,'+914428364951','Open 24 hours',NULL,'2026-11-20 07:49:26','Government'),(35,'SIMS Hospital Blood Centre','Hospital','1 Jawaharlal Nehru Salai, Vadapalani, Chennai, Tamil Nadu 600026','Chennai',13.0531000,80.2097000,'+914420002001','Open 24 hours',NULL,'2026-11-20 07:49:26','Private'),(36,'Kauvery Hospital Blood Centre','Hospital','81 TT Krishnamachari Rd, Alwarpet, Chennai, Tamil Nadu 600018','Chennai',13.0336000,80.2514000,'+914440006000','Open 24 hours',NULL,'2026-11-20 07:49:26','Private'),(37,'Indian Red Cross Society Blood Bank','Blood Bank','50 Montieth Rd, Egmore, Chennai, Tamil Nadu 600008','Chennai',13.0732000,80.2588000,'+914428554425','Open 24 hours',NULL,'2026-11-20 07:49:26','Blood Bank'),(38,'Rotary Central TTK VHS Blood Bank','Blood Bank','Rajiv Gandhi Salai, Taramani, Chennai, Tamil Nadu 600113','Chennai',12.9863000,80.2429000,'+914422541972','Open 24 hours',NULL,'2026-11-20 07:49:26','Blood Bank'),(39,'Saveetha Medical College and Hospital','Hospital blood centre','Saveetha Nagar, Thandalam, Poonamallee High Rd, Chennai, Tamil Nadu 602105','Chennai',13.0280000,80.0170000,'+91 44 2681 1234','Open 24 hours',NULL,'2026-11-20 08:59:59','Multi-speciality'),(40,'Saveetha Hospital (Poonamallee Urban Health Centre)','Hospital','No 162 Poonamallee High Rd, Chennai, Tamil Nadu 600056','Chennai',13.0489000,80.0882000,'+91 44 2681 1122','Open 24 hours',NULL,'2026-11-20 08:59:59','Multi-speciality'),(41,'MGM Healthcare','Hospital blood centre','No 72 Nelson Manickam Rd, Aminjikarai, Chennai, Tamil Nadu 600029','Chennai',13.0722000,80.2227000,'+91 44 4524 2424','Open 24 hours',NULL,'2026-11-20 08:59:59','Multi-speciality'),(42,'Dr. Mehta\'s Hospitals (Chetpet)','Hospital blood centre','2 McNichols Rd, Chetpet, Chennai, Tamil Nadu 600031','Chennai',13.0700000,80.2410000,'+91 44 4227 1001','Open 24 hours',NULL,'2026-11-20 08:59:59','Multi-speciality'),(43,'Dr. Mehta\'s Hospitals (Velappanchavadi)','Hospital','No 50 Poonamallee High Rd, Velappanchavadi, Chennai, Tamil Nadu 600077','Chennai',13.0560000,80.1340000,'+91 44 4227 1002','Open 24 hours',NULL,'2026-11-20 08:59:59','Multi-speciality'),(44,'Apollo Hospitals (Greams Road)','Hospital blood centre','21 Greams Lane, Thousand Lights, Chennai, Tamil Nadu 600006','Chennai',13.0601000,80.2520000,'+91 44 2829 0200','Open 24 hours',NULL,'2026-11-20 08:59:59','Multi-speciality'),(45,'Apollo Speciality Hospitals (Vanagaram)','Hospital blood centre','No 64 Vanagaram-Ambattur Main Rd, Kil Ayanambakkam, Chennai, Tamil Nadu 600095','Chennai',13.0652000,80.1492000,'+91 44 2653 7777','Open 24 hours',NULL,'2026-11-20 08:59:59','Multi-speciality'),(46,'SIMS Hospital (Vadapalani)','Hospital blood centre','1 Jawaharlal Nehru Salai, Vadapalani, Chennai, Tamil Nadu 600026','Chennai',13.0531000,80.2097000,'+91 44 2000 3000','Open 24 hours',NULL,'2026-11-20 08:59:59','Private'),(47,'Kauvery Hospital (Alwarpet)','Hospital blood centre','81 TT Krishnamachari Rd, Alwarpet, Chennai, Tamil Nadu 600018','Chennai',13.0336000,80.2514000,'+91 44 4000 6000','Open 24 hours',NULL,'2026-11-20 08:59:59','Private'),(48,'Fortis Malar Hospital (Adyar)','Hospital blood centre','52 1st Main Rd, Gandhi Nagar, Adyar, Chennai, Tamil Nadu 600020','Chennai',13.0067000,80.2575000,'+91 44 4289 2222','Open 24 hours',NULL,'2026-11-20 08:59:59','Multi-speciality'),(49,'MIOT International','Hospital blood centre','4/112 Mount Poonamallee Rd, Manapakkam, Chennai, Tamil Nadu 600089','Chennai',13.0232000,80.1873000,'+91 44 4200 2288','Open 24 hours',NULL,'2026-11-20 08:59:59','Multi-speciality'),(50,'Sri Ramachandra Medical Centre (Porur)','Hospital blood centre','No 1 Ramachandra Nagar, Porur, Chennai, Tamil Nadu 600116','Chennai',13.0368000,80.1432000,'+91 44 4592 8500','Open 24 hours',NULL,'2026-11-20 08:59:59','Multi-speciality'),(51,'Rajiv Gandhi Government General Hospital','Hospital blood centre','EVR Periyar Salai, Park Town, Chennai, Tamil Nadu 600003','Chennai',13.0805000,80.2801000,'+91 44 2530 5000','Open 24 hours',NULL,'2026-11-20 08:59:59','Government'),(52,'Kilpauk Medical College Hospital','Hospital blood centre','822 Poonamallee High Rd, Kilpauk, Chennai, Tamil Nadu 600010','Chennai',13.0800000,80.2400000,'+91 44 2836 4951','Open 24 hours',NULL,'2026-11-20 08:59:59','Government');
/*!40000 ALTER TABLE `blood_banks` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `blood_compatibility`
--

DROP TABLE IF EXISTS `blood_compatibility`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `blood_compatibility` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `recipient_group` varchar(5) NOT NULL,
  `donor_group` varchar(5) NOT NULL,
  `is_compatible` tinyint(1) NOT NULL DEFAULT 1,
  `compatibility_score` int(11) NOT NULL DEFAULT 100,
  `notes` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_compat` (`recipient_group`,`donor_group`),
  KEY `idx_compat_recipient` (`recipient_group`),
  KEY `idx_compat_donor` (`donor_group`)
) ENGINE=InnoDB AUTO_INCREMENT=65 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blood_compatibility`
--

LOCK TABLES `blood_compatibility` WRITE;
/*!40000 ALTER TABLE `blood_compatibility` DISABLE KEYS */;
INSERT INTO `blood_compatibility` VALUES (1,'O-','O-',1,100,'Exact match - universal erythrocyte donor'),(2,'O-','O+',0,0,'Incompatible: Rh positive to Rh negative'),(3,'O-','A-',0,0,'Incompatible: Anti-A antibodies present'),(4,'O-','A+',0,0,'Incompatible'),(5,'O-','B-',0,0,'Incompatible: Anti-B antibodies present'),(6,'O-','B+',0,0,'Incompatible'),(7,'O-','AB-',0,0,'Incompatible'),(8,'O-','AB+',0,0,'Incompatible'),(9,'O+','O+',1,100,'Exact match'),(10,'O+','O-',1,85,'Compatible universal donor'),(11,'O+','A+',0,0,'Incompatible'),(12,'O+','A-',0,0,'Incompatible'),(13,'O+','B+',0,0,'Incompatible'),(14,'O+','B-',0,0,'Incompatible'),(15,'O+','AB+',0,0,'Incompatible'),(16,'O+','AB-',0,0,'Incompatible'),(17,'A-','A-',1,100,'Exact match'),(18,'A-','O-',1,85,'Compatible secondary match'),(19,'A-','A+',0,0,'Incompatible: Rh positive to Rh negative'),(20,'A-','O+',0,0,'Incompatible: Rh positive to Rh negative'),(21,'A-','B-',0,0,'Incompatible'),(22,'A-','B+',0,0,'Incompatible'),(23,'A-','AB-',0,0,'Incompatible'),(24,'A-','AB+',0,0,'Incompatible'),(25,'A+','A+',1,100,'Exact match'),(26,'A+','A-',1,90,'Compatible match'),(27,'A+','O+',1,80,'Compatible secondary match'),(28,'A+','O-',1,75,'Compatible universal match'),(29,'A+','B+',0,0,'Incompatible'),(30,'A+','B-',0,0,'Incompatible'),(31,'A+','AB+',0,0,'Incompatible'),(32,'A+','AB-',0,0,'Incompatible'),(33,'B-','B-',1,100,'Exact match'),(34,'B-','O-',1,85,'Compatible secondary match'),(35,'B-','B+',0,0,'Incompatible: Rh positive to Rh negative'),(36,'B-','O+',0,0,'Incompatible: Rh positive to Rh negative'),(37,'B-','A-',0,0,'Incompatible'),(38,'B-','A+',0,0,'Incompatible'),(39,'B-','AB-',0,0,'Incompatible'),(40,'B-','AB+',0,0,'Incompatible'),(41,'B+','B+',1,100,'Exact match'),(42,'B+','B-',1,90,'Compatible match'),(43,'B+','O+',1,80,'Compatible secondary match'),(44,'B+','O-',1,75,'Compatible universal match'),(45,'B+','A+',0,0,'Incompatible'),(46,'B+','A-',0,0,'Incompatible'),(47,'B+','AB+',0,0,'Incompatible'),(48,'B+','AB-',0,0,'Incompatible'),(49,'AB-','AB-',1,100,'Exact match'),(50,'AB-','A-',1,85,'Compatible secondary match'),(51,'AB-','B-',1,85,'Compatible secondary match'),(52,'AB-','O-',1,75,'Compatible universal match'),(53,'AB-','AB+',0,0,'Incompatible: Rh positive to Rh negative'),(54,'AB-','A+',0,0,'Incompatible'),(55,'AB-','B+',0,0,'Incompatible'),(56,'AB-','O+',0,0,'Incompatible'),(57,'AB+','AB+',1,100,'Exact match'),(58,'AB+','AB-',1,90,'Compatible match'),(59,'AB+','A+',1,85,'Compatible match'),(60,'AB+','A-',1,80,'Compatible match'),(61,'AB+','B+',1,85,'Compatible match'),(62,'AB+','B-',1,80,'Compatible match'),(63,'AB+','O+',1,75,'Compatible match'),(64,'AB+','O-',1,70,'Compatible match');
/*!40000 ALTER TABLE `blood_compatibility` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `blood_requests`
--

DROP TABLE IF EXISTS `blood_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `blood_requests` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `request_code` varchar(20) NOT NULL,
  `recipient_id` int(11) NOT NULL,
  `blood_group` varchar(5) NOT NULL,
  `units_needed` int(11) NOT NULL DEFAULT 1,
  `units_fulfilled` int(11) NOT NULL DEFAULT 0,
  `hospital_id` int(11) DEFAULT NULL,
  `hospital_name` varchar(150) NOT NULL,
  `hospital_address` varchar(255) DEFAULT NULL,
  `lat` decimal(10,7) NOT NULL,
  `lng` decimal(10,7) NOT NULL,
  `needed_by` varchar(100) NOT NULL DEFAULT 'Today, 2:00 PM',
  `urgency` enum('ROUTINE','URGENT','CRITICAL') NOT NULL DEFAULT 'URGENT',
  `status` enum('PENDING','ACCEPTED','MATCHED','DONOR_SELECTED','TRAVELLING','REACHED_HOSPITAL','SCREENING','FULFILLED','CANCELLED','EXPIRED') DEFAULT 'PENDING',
  `alert_radius_km` float NOT NULL DEFAULT 3,
  `contact_phone` varchar(25) NOT NULL,
  `contact_name` varchar(100) DEFAULT NULL,
  `note` text DEFAULT NULL,
  `accepted_donor_id` int(11) DEFAULT NULL,
  `accepted_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `search_radius_km` decimal(5,2) DEFAULT 5.00,
  `selected_donor_id` int(10) unsigned DEFAULT NULL,
  `request_type` enum('EMERGENCY','NORMAL') DEFAULT 'EMERGENCY',
  `patient_name` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `request_code` (`request_code`),
  KEY `recipient_id` (`recipient_id`),
  KEY `hospital_id` (`hospital_id`),
  KEY `accepted_donor_id` (`accepted_donor_id`),
  KEY `idx_requests_blood_group` (`blood_group`),
  KEY `idx_requests_status` (`status`),
  KEY `idx_requests_urgency` (`urgency`),
  KEY `idx_requests_coords` (`lat`,`lng`),
  KEY `idx_requests_created_at` (`created_at`),
  CONSTRAINT `blood_requests_ibfk_1` FOREIGN KEY (`recipient_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `blood_requests_ibfk_2` FOREIGN KEY (`hospital_id`) REFERENCES `blood_banks` (`id`) ON DELETE SET NULL,
  CONSTRAINT `blood_requests_ibfk_3` FOREIGN KEY (`accepted_donor_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blood_requests`
--

LOCK TABLES `blood_requests` WRITE;
/*!40000 ALTER TABLE `blood_requests` DISABLE KEYS */;
INSERT INTO `blood_requests` VALUES (3,'BL8720',4,'B+',2,0,NULL,'Rajiv Gandhi Govt General Hospital Blood Bank','EVR Periyar Salai, Park Town, Chennai, Tamil Nadu 600003',13.0805000,80.2801000,'Today, 2:00 PM','ROUTINE','PENDING',5,'+91 98401 23456',NULL,NULL,NULL,NULL,'2026-11-20 04:00:50','2026-11-20 04:00:50',5.00,NULL,'EMERGENCY',NULL),(4,'BL9574',4,'B+',2,0,NULL,'Rajiv Gandhi Govt General Hospital Blood Bank','EVR Periyar Salai, Park Town, Chennai, Tamil Nadu 600003',13.0805000,80.2801000,'Today, 2:00 PM','URGENT','DONOR_SELECTED',5,'+91 98401 23456',NULL,NULL,NULL,NULL,'2026-11-20 04:02:11','2026-11-20 04:02:44',5.00,14,'EMERGENCY',NULL),(5,'BL8551',4,'B+',2,0,NULL,'Rajiv Gandhi Govt General Hospital Blood Bank','EVR Periyar Salai, Park Town, Chennai, Tamil Nadu 600003',13.0805000,80.2801000,'Today, 2:00 PM','URGENT','DONOR_SELECTED',30,'+91 98401 23456',NULL,NULL,NULL,NULL,'2026-11-20 04:13:30','2026-11-20 04:13:47',5.00,14,'EMERGENCY',NULL),(6,'BL7650',4,'B+',2,0,NULL,'Nearest Hospital (Mevalurkuppam)','22H8+5H2, Mevalurkuppam, Tamil Nadu 602105, India',13.0278430,80.0161605,'Today, 2:00 PM','URGENT','PENDING',30,'+91 98401 23456',NULL,NULL,NULL,NULL,'2026-11-20 06:53:54','2026-11-20 06:54:14',5.00,NULL,'EMERGENCY',NULL),(7,'BL4681',26,'B+',2,0,NULL,'Saveetha Hospital (Poonamallee Urban Health Centre)','No 162 Poonamallee High Rd, Chennai, Tamil Nadu 600056',13.0489000,80.0882000,'Today, ASAP','URGENT','CANCELLED',10,'9043738837',NULL,NULL,NULL,NULL,'2026-11-24 04:11:04','2026-11-25 06:51:42',5.00,NULL,'EMERGENCY','Patient (Saveetha Hospital (Poonamallee Urban Health Centre))');
/*!40000 ALTER TABLE `blood_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `donations`
--

DROP TABLE IF EXISTS `donations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `donations` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `donation_code` varchar(20) NOT NULL,
  `donor_id` int(11) NOT NULL,
  `request_id` int(11) DEFAULT NULL,
  `blood_bank_id` int(11) DEFAULT NULL,
  `facility_name` varchar(150) NOT NULL,
  `blood_group` varchar(5) NOT NULL,
  `units` int(11) NOT NULL DEFAULT 1,
  `donation_type` varchar(50) NOT NULL DEFAULT 'Whole blood',
  `donation_date` date NOT NULL,
  `source_tag` varchar(50) NOT NULL DEFAULT 'Self-reported',
  `verified` tinyint(1) NOT NULL DEFAULT 0,
  `certificate_url` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `donation_code` (`donation_code`),
  KEY `request_id` (`request_id`),
  KEY `blood_bank_id` (`blood_bank_id`),
  KEY `idx_donations_donor` (`donor_id`,`donation_date`),
  KEY `idx_donations_created_at` (`created_at`),
  CONSTRAINT `donations_ibfk_1` FOREIGN KEY (`donor_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `donations_ibfk_2` FOREIGN KEY (`request_id`) REFERENCES `blood_requests` (`id`) ON DELETE SET NULL,
  CONSTRAINT `donations_ibfk_3` FOREIGN KEY (`blood_bank_id`) REFERENCES `blood_banks` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donations`
--

LOCK TABLES `donations` WRITE;
/*!40000 ALTER TABLE `donations` DISABLE KEYS */;
/*!40000 ALTER TABLE `donations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `donor_settings`
--

DROP TABLE IF EXISTS `donor_settings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `donor_settings` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `nearby_requests_alert` tinyint(1) NOT NULL DEFAULT 1,
  `urgent_alerts` tinyint(1) NOT NULL DEFAULT 1,
  `sound_vibration` tinyint(1) NOT NULL DEFAULT 1,
  `alert_radius_km` float NOT NULL DEFAULT 5,
  `geofence_enabled` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  CONSTRAINT `donor_settings_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donor_settings`
--

LOCK TABLES `donor_settings` WRITE;
/*!40000 ALTER TABLE `donor_settings` DISABLE KEYS */;
/*!40000 ALTER TABLE `donor_settings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `donor_tracking_sessions`
--

DROP TABLE IF EXISTS `donor_tracking_sessions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `donor_tracking_sessions` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `equest_id` int(11) DEFAULT NULL,
  `ecipient_id` int(11) NOT NULL,
  `donor_id` int(11) NOT NULL,
  `status` enum('REQUESTED','ACCEPTED','REJECTED','ACTIVE','STOPPED') DEFAULT 'REQUESTED',
  `donor_lat` decimal(10,7) DEFAULT NULL,
  `donor_lng` decimal(10,7) DEFAULT NULL,
  `donor_accuracy` float DEFAULT NULL,
  `distance_km` float DEFAULT NULL,
  `last_location_update` datetime DEFAULT NULL,
  `permission_granted_at` datetime DEFAULT NULL,
  `stopped_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `ecipient_id` (`ecipient_id`),
  KEY `donor_id` (`donor_id`),
  KEY `idx_tracking_status` (`status`),
  KEY `idx_tracking_req` (`equest_id`,`donor_id`),
  CONSTRAINT `donor_tracking_sessions_ibfk_1` FOREIGN KEY (`ecipient_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `donor_tracking_sessions_ibfk_2` FOREIGN KEY (`donor_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donor_tracking_sessions`
--

LOCK TABLES `donor_tracking_sessions` WRITE;
/*!40000 ALTER TABLE `donor_tracking_sessions` DISABLE KEYS */;
/*!40000 ALTER TABLE `donor_tracking_sessions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `donors`
--

DROP TABLE IF EXISTS `donors`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `donors` (
  `donor_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `full_name` varchar(120) NOT NULL,
  `phone_number` varchar(25) DEFAULT NULL,
  `email` varchar(120) DEFAULT NULL,
  `blood_group` varchar(5) NOT NULL,
  `age` int(11) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `gender` enum('Male','Female','Other') NOT NULL DEFAULT 'Other',
  `city` varchar(100) DEFAULT NULL,
  `area` varchar(150) DEFAULT NULL,
  `latitude` decimal(10,7) DEFAULT NULL,
  `longitude` decimal(10,7) DEFAULT NULL,
  `availability_status` enum('available','unavailable') NOT NULL DEFAULT 'available',
  `last_donation_date` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`donor_id`),
  UNIQUE KEY `user_id` (`user_id`),
  KEY `idx_donors_bg_avail` (`blood_group`,`availability_status`),
  KEY `idx_donors_loc` (`latitude`,`longitude`),
  CONSTRAINT `fk_donors_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=94 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donors`
--

LOCK TABLES `donors` WRITE;
/*!40000 ALTER TABLE `donors` DISABLE KEYS */;
INSERT INTO `donors` VALUES (4,29,'kevina',NULL,'kevi123@gmail.com','O+',25,NULL,'Other','Tamil Nadu','Chennai',13.0827000,80.2707000,'available',NULL,'2026-11-27 06:35:05','2026-11-27 06:35:05'),(13,34,'rithish',NULL,'rithish123@gmail.com','O+',25,NULL,'Other','Tamil Nadu','Chennai',13.0827000,80.2707000,'available',NULL,'2026-11-27 07:13:48','2026-11-27 07:13:48'),(30,40,'kaviya','7845048573','kaviya123@gmail.com','A+',19,NULL,'Female','Tamil Nadu','Chennai',13.0278445,80.0162254,'available',NULL,'2026-11-30 03:46:45','2026-12-01 07:15:59'),(74,26,'pavithra','9043738837','pavi29@gmail.com','B+',22,NULL,'Female','Tamil Nadu','Chennai',13.0278283,80.0161195,'unavailable',NULL,'2026-12-01 07:20:36','2026-12-02 04:22:09');
/*!40000 ALTER TABLE `donors` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `emergency_audit_logs`
--

DROP TABLE IF EXISTS `emergency_audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `emergency_audit_logs` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `emergency_request_id` int(10) unsigned NOT NULL,
  `actor_id` int(11) NOT NULL,
  `action` varchar(80) NOT NULL,
  `details` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `emergency_request_id` (`emergency_request_id`),
  CONSTRAINT `emergency_audit_logs_ibfk_1` FOREIGN KEY (`emergency_request_id`) REFERENCES `emergency_requests` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `emergency_audit_logs`
--

LOCK TABLES `emergency_audit_logs` WRITE;
/*!40000 ALTER TABLE `emergency_audit_logs` DISABLE KEYS */;
/*!40000 ALTER TABLE `emergency_audit_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `emergency_donor_responses`
--

DROP TABLE IF EXISTS `emergency_donor_responses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `emergency_donor_responses` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `emergency_request_id` int(10) unsigned NOT NULL,
  `donor_id` int(11) NOT NULL,
  `distance_km` decimal(6,2) NOT NULL,
  `notification_status` enum('SENT','DELIVERED','FAILED') DEFAULT 'SENT',
  `response_status` enum('PENDING','ACCEPTED','REJECTED','EXPIRED') DEFAULT 'PENDING',
  `notified_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `responded_at` datetime DEFAULT NULL,
  `eligibility_status` varchar(50) DEFAULT 'ELIGIBLE',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_emergency_donor` (`emergency_request_id`,`donor_id`),
  KEY `idx_response_status` (`response_status`),
  KEY `donor_id` (`donor_id`),
  CONSTRAINT `emergency_donor_responses_ibfk_1` FOREIGN KEY (`emergency_request_id`) REFERENCES `emergency_requests` (`id`) ON DELETE CASCADE,
  CONSTRAINT `emergency_donor_responses_ibfk_2` FOREIGN KEY (`donor_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `emergency_donor_responses`
--

LOCK TABLES `emergency_donor_responses` WRITE;
/*!40000 ALTER TABLE `emergency_donor_responses` DISABLE KEYS */;
/*!40000 ALTER TABLE `emergency_donor_responses` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `emergency_requests`
--

DROP TABLE IF EXISTS `emergency_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `emergency_requests` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `emergency_code` varchar(20) NOT NULL,
  `requester_id` int(11) NOT NULL,
  `patient_name` varchar(120) NOT NULL,
  `patient_age` int(11) NOT NULL,
  `blood_group` varchar(5) NOT NULL,
  `units_required` int(11) NOT NULL DEFAULT 1,
  `hospital_name` varchar(200) NOT NULL,
  `hospital_address` varchar(255) NOT NULL,
  `hospital_latitude` decimal(10,7) NOT NULL,
  `hospital_longitude` decimal(10,7) NOT NULL,
  `contact_name` varchar(120) NOT NULL,
  `contact_phone` varchar(25) NOT NULL,
  `urgency` enum('ROUTINE','URGENT','CRITICAL') NOT NULL DEFAULT 'URGENT',
  `required_datetime` varchar(100) NOT NULL,
  `additional_notes` text DEFAULT NULL,
  `search_radius_km` decimal(5,2) DEFAULT 5.00,
  `request_status` enum('CREATED','SEARCHING','DONORS_NOTIFIED','DONOR_ACCEPTED','CONTACTED','DONATION_IN_PROGRESS','FULFILLED','CANCELLED','EXPIRED') NOT NULL DEFAULT 'CREATED',
  `accepted_donor_id` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `closed_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `emergency_code` (`emergency_code`),
  KEY `idx_emergency_status` (`request_status`),
  KEY `idx_emergency_blood_group` (`blood_group`),
  KEY `idx_emergency_hospital_coords` (`hospital_latitude`,`hospital_longitude`),
  KEY `requester_id` (`requester_id`),
  CONSTRAINT `emergency_requests_ibfk_1` FOREIGN KEY (`requester_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `emergency_requests`
--

LOCK TABLES `emergency_requests` WRITE;
/*!40000 ALTER TABLE `emergency_requests` DISABLE KEYS */;
/*!40000 ALTER TABLE `emergency_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `geofences`
--

DROP TABLE IF EXISTS `geofences`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `geofences` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `owner_type` enum('donor_area','request_hospital') NOT NULL,
  `user_id` int(11) DEFAULT NULL,
  `request_id` int(11) DEFAULT NULL,
  `lat` decimal(10,7) NOT NULL,
  `lng` decimal(10,7) NOT NULL,
  `radius_m` float NOT NULL DEFAULT 3000,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `request_id` (`request_id`),
  KEY `idx_geofences_coords` (`lat`,`lng`),
  KEY `idx_geofences_active` (`is_active`),
  KEY `idx_geofences_owner` (`owner_type`,`is_active`),
  CONSTRAINT `geofences_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `geofences_ibfk_2` FOREIGN KEY (`request_id`) REFERENCES `blood_requests` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `geofences`
--

LOCK TABLES `geofences` WRITE;
/*!40000 ALTER TABLE `geofences` DISABLE KEYS */;
/*!40000 ALTER TABLE `geofences` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `location_logs`
--

DROP TABLE IF EXISTS `location_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `location_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `lat` decimal(10,7) NOT NULL,
  `lng` decimal(10,7) NOT NULL,
  `accuracy` float DEFAULT NULL,
  `recorded_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_loc_user_time` (`user_id`,`recorded_at`),
  KEY `idx_loc_coords` (`lat`,`lng`),
  CONSTRAINT `location_logs_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=153 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `location_logs`
--

LOCK TABLES `location_logs` WRITE;
/*!40000 ALTER TABLE `location_logs` DISABLE KEYS */;
INSERT INTO `location_logs` VALUES (1,4,13.0278404,80.0161578,100,'2026-11-19 08:15:03'),(2,4,13.0278197,80.0161384,100,'2026-11-19 09:09:28'),(3,4,13.0278406,80.0161204,100,'2026-11-20 03:59:27'),(4,4,13.0278579,80.0161616,17.997,'2026-11-20 04:14:27'),(5,4,13.0278550,80.0162038,100,'2026-11-20 06:52:43'),(6,26,13.0278360,80.0161577,14.258,'2026-11-23 03:50:28'),(7,26,13.0278369,80.0161343,14.007,'2026-11-23 04:39:02'),(8,26,13.0278369,80.0161343,100,'2026-11-23 05:12:57'),(9,26,13.0278351,80.0160716,13.436,'2026-11-23 06:43:09'),(11,26,13.0278458,80.0161383,16.089,'2026-11-24 03:40:07'),(12,26,13.0278516,80.0162093,100,'2026-11-24 04:08:04'),(13,26,13.0278397,80.0161177,13.753,'2026-11-24 06:54:49'),(14,26,13.0278275,80.0162207,100,'2026-11-24 07:10:28'),(15,26,13.0278356,80.0162084,13.907,'2026-11-24 08:48:12'),(16,26,13.0278186,80.0162230,21.932,'2026-11-25 06:50:20'),(17,26,13.0278409,80.0162260,13.55,'2026-11-25 07:21:03'),(18,26,13.0278278,80.0162129,14.405,'2026-11-25 08:23:28'),(19,26,13.0278518,80.0162297,12.576,'2026-11-25 08:38:28'),(20,26,13.0278506,80.0162025,15.232,'2026-11-25 08:53:32'),(21,26,13.0278960,80.0161593,100,'2026-11-25 09:11:01'),(22,26,13.0278418,80.0161629,20.435,'2026-11-26 02:50:28'),(23,26,13.0278406,80.0162415,100,'2026-11-26 03:06:05'),(24,26,13.0278501,80.0161783,100,'2026-11-26 03:36:16'),(25,26,13.0278406,80.0162252,100,'2026-11-26 03:51:17'),(26,26,13.0278611,80.0161781,23.453,'2026-11-26 04:22:30'),(27,26,13.0278517,80.0161839,13.194,'2026-11-26 08:27:07'),(28,26,13.0278354,80.0161685,100,'2026-11-27 04:37:02'),(29,26,13.0278232,80.0161676,100,'2026-11-27 04:52:03'),(31,26,13.0278489,80.0162076,13.136,'2026-11-27 05:22:53'),(32,26,13.0278456,80.0161836,13.7,'2026-11-27 06:37:24'),(33,26,13.0278437,80.0161850,100,'2026-11-27 06:52:24'),(34,26,13.0278437,80.0161851,100,'2026-11-27 07:07:25'),(35,26,13.0278104,80.0161392,100,'2026-11-27 07:22:25'),(36,26,13.0278104,80.0161392,100,'2026-11-27 07:31:18'),(37,26,13.0278387,80.0161720,13.791,'2026-11-27 07:33:23'),(38,26,13.0278308,80.0162184,14.62,'2026-11-27 07:34:00'),(39,26,13.0278308,80.0162184,100,'2026-11-27 07:39:31'),(40,26,13.0278383,80.0162018,13.683,'2026-11-27 07:49:39'),(41,26,13.0278383,80.0162018,13.683,'2026-11-27 07:52:31'),(42,26,13.0278268,80.0162012,14.158,'2026-11-27 07:58:08'),(43,26,13.0278198,80.0161735,17.545,'2026-11-27 07:58:48'),(44,26,13.0278460,80.0162479,15.027,'2026-11-27 07:59:51'),(45,26,13.0278303,80.0162538,13.952,'2026-11-27 08:15:00'),(46,26,13.0278237,80.0162287,16.064,'2026-11-28 04:31:24'),(47,26,13.0278336,80.0161764,14.528,'2026-11-28 04:32:13'),(48,26,13.0278347,80.0162471,15.776,'2026-11-28 05:08:59'),(49,26,13.0278327,80.0161840,21.803,'2026-11-28 05:10:20'),(50,26,13.0278149,80.0161487,16.033,'2026-11-30 03:53:18'),(51,26,13.0278370,80.0162207,14.728,'2026-11-30 03:54:13'),(52,26,13.0278313,80.0161564,17.236,'2026-11-30 03:55:31'),(53,26,13.0278447,80.0162022,16.175,'2026-11-30 04:42:03'),(54,26,13.0278250,80.0161949,18.961,'2026-11-30 04:42:47'),(55,26,13.0278250,80.0161585,22.128,'2026-11-30 04:43:58'),(56,44,13.0278958,80.0162538,18.122,'2026-11-30 05:00:34'),(57,44,13.0278509,80.0162761,15.118,'2026-11-30 05:01:12'),(58,44,13.0278813,80.0162819,13.978,'2026-11-30 05:01:48'),(59,26,13.0278479,80.0161831,15.322,'2026-11-30 07:10:45'),(60,26,13.0278376,80.0162042,100,'2026-11-30 07:26:34'),(61,26,13.0278452,80.0161852,19.767,'2026-11-30 07:27:12'),(62,26,13.0278476,80.0162230,12.915,'2026-11-30 07:27:45'),(63,26,13.0278331,80.0160763,22.822,'2026-11-30 07:28:39'),(64,26,13.0278452,80.0161778,15.675,'2026-11-30 07:29:28'),(65,26,13.0278309,80.0161933,15.106,'2026-11-30 07:30:32'),(66,26,13.0281132,80.0162874,100,'2026-11-30 07:40:13'),(67,26,13.0281132,80.0162874,100,'2026-11-30 07:40:45'),(68,26,13.0281132,80.0162874,100,'2026-11-30 07:41:30'),(69,26,13.0278677,80.0161963,13.768,'2026-11-30 07:42:17'),(70,26,13.0278533,80.0161724,19.217,'2026-11-30 07:42:57'),(71,40,13.0278397,80.0161865,18.316,'2026-11-30 07:43:15'),(72,26,13.0281132,80.0162874,100,'2026-11-30 07:43:42'),(73,40,13.0278327,80.0161050,13.369,'2026-11-30 07:43:48'),(74,26,13.0281132,80.0162874,100,'2026-11-30 07:44:19'),(75,40,13.0278396,80.0161672,15.128,'2026-11-30 07:44:24'),(76,26,13.0281132,80.0162874,100,'2026-11-30 07:44:59'),(77,40,13.0278422,80.0161346,13.926,'2026-11-30 07:45:07'),(78,26,13.0281132,80.0162874,100,'2026-11-30 07:45:39'),(79,40,13.0278309,80.0161565,14.366,'2026-11-30 07:45:42'),(80,26,13.0281132,80.0162874,100,'2026-11-30 07:46:18'),(81,40,13.0278437,80.0161671,13.844,'2026-11-30 07:46:24'),(82,26,13.0281132,80.0162874,100,'2026-11-30 07:50:49'),(83,40,13.0278437,80.0161671,13.844,'2026-11-30 07:51:14'),(84,26,13.0281132,80.0162874,100,'2026-11-30 07:51:24'),(85,40,13.0278445,80.0162254,13.857,'2026-11-30 07:51:52'),(86,26,13.0281132,80.0162874,100,'2026-11-30 07:52:30'),(87,26,13.0278696,80.0162366,47.75,'2026-11-30 07:53:01'),(88,26,13.0278696,80.0162366,47.75,'2026-11-30 07:53:01'),(89,26,13.0273477,80.0148897,100,'2026-11-30 08:18:47'),(90,26,13.0281132,80.0162874,100,'2026-11-30 08:19:40'),(91,26,13.0278544,80.0161197,65.866,'2026-11-30 08:20:17'),(92,26,13.0278544,80.0161197,65.866,'2026-11-30 08:20:17'),(93,26,13.0281132,80.0162874,100,'2026-11-30 08:20:53'),(94,26,13.0281132,80.0162874,100,'2026-11-30 08:21:33'),(95,26,13.0278897,80.0162161,41.111,'2026-11-30 08:22:10'),(96,26,13.0281132,80.0162874,100,'2026-11-30 08:22:42'),(97,26,13.0281132,80.0162874,100,'2026-11-30 08:23:21'),(98,26,13.0278397,80.0161531,14.651,'2026-12-01 02:52:52'),(99,26,13.0278281,80.0161342,19.98,'2026-12-01 02:53:31'),(100,26,13.0278334,80.0161486,13.568,'2026-12-01 02:54:27'),(101,26,13.0278279,80.0161126,12.839,'2026-12-01 02:55:19'),(102,26,13.0278324,80.0162178,16.014,'2026-12-01 02:57:53'),(103,26,13.0278283,80.0162063,13.686,'2026-12-01 03:14:25'),(104,26,13.0278348,80.0161704,15.253,'2026-12-01 03:15:20'),(105,26,13.0278277,80.0162215,14.874,'2026-12-01 03:15:55'),(106,26,13.0278274,80.0162354,13.569,'2026-12-01 03:26:33'),(107,26,13.0278291,80.0162390,16.901,'2026-12-01 03:28:28'),(108,26,13.0278364,80.0162216,14.309,'2026-12-01 04:11:26'),(109,26,13.0278308,80.0161329,15.791,'2026-12-01 04:22:22'),(110,26,13.0278466,80.0161891,18.752,'2026-12-01 04:23:35'),(111,26,13.0278216,80.0162277,15.772,'2026-12-01 04:24:31'),(112,26,13.0278457,80.0162237,18.306,'2026-12-01 04:45:13'),(113,26,13.0278433,80.0162012,14.328,'2026-12-01 04:47:58'),(114,26,13.0278278,80.0161480,100,'2026-12-01 04:53:25'),(115,26,13.0278390,80.0162787,14.018,'2026-12-01 04:54:19'),(116,26,13.0278214,80.0162516,18.949,'2026-12-01 05:10:56'),(117,26,13.0278214,80.0162516,100,'2026-12-01 05:15:38'),(118,26,13.0278295,80.0162038,19.045,'2026-12-01 05:21:15'),(119,26,13.0278295,80.0162038,19.045,'2026-12-01 05:21:15'),(120,26,13.0278375,80.0161709,15.862,'2026-12-01 05:21:38'),(121,26,13.0278499,80.0162065,17.324,'2026-12-01 05:22:12'),(122,26,13.0278499,80.0162065,100,'2026-12-01 05:27:23'),(123,26,13.0278324,80.0162020,14.012,'2026-12-01 05:27:37'),(124,26,13.0278324,80.0162020,14.012,'2026-12-01 05:27:51'),(125,26,13.0278545,80.0162053,16.097,'2026-12-01 05:28:07'),(126,26,13.0278506,80.0161578,26.205,'2026-12-01 05:29:31'),(127,26,13.0278319,80.0161867,15.308,'2026-12-01 05:30:15'),(128,26,13.0278604,80.0162117,14.656,'2026-12-01 05:32:09'),(129,26,13.0278256,80.0161487,17.297,'2026-12-01 05:32:26'),(130,26,13.0278335,80.0161441,13.767,'2026-12-01 05:35:09'),(131,26,13.0278367,80.0162120,14.042,'2026-12-01 06:51:27'),(132,26,13.0278322,80.0161329,14.609,'2026-12-01 06:53:48'),(133,26,13.0278274,80.0161543,15.073,'2026-12-01 06:54:51'),(134,26,13.0278442,80.0161769,17.05,'2026-12-01 06:55:18'),(135,26,13.0278325,80.0162061,14.511,'2026-12-01 06:56:21'),(136,26,13.0278368,80.0161932,14.232,'2026-12-01 06:56:42'),(137,26,13.0278205,80.0162015,16.098,'2026-12-01 06:57:07'),(138,26,13.0278338,80.0161900,14.717,'2026-12-01 07:00:12'),(139,26,13.0278277,80.0161605,15.369,'2026-12-01 07:02:34'),(140,26,13.0278284,80.0161463,15.044,'2026-12-01 07:14:22'),(141,26,13.0278284,80.0161463,100,'2026-12-01 07:20:28'),(142,26,13.0278388,80.0161486,14.187,'2026-12-01 07:20:38'),(143,26,13.0278486,80.0162223,13.837,'2026-12-02 04:18:52'),(144,26,13.0278660,80.0162752,12.644,'2026-12-02 04:19:20'),(145,26,13.0278984,80.0162317,20.282,'2026-12-02 04:19:34'),(146,26,13.0279308,80.0162642,14.345,'2026-12-02 04:20:25'),(147,26,13.0278509,80.0162431,13.075,'2026-12-02 04:20:45'),(148,26,13.0278408,80.0162126,14.49,'2026-12-02 04:21:51'),(149,26,13.0278283,80.0161195,17.292,'2026-12-02 04:22:05'),(150,26,13.0278504,80.0162174,17.044,'2026-12-02 04:22:45'),(151,26,13.0278435,80.0162215,16.218,'2026-12-02 04:23:02'),(152,26,13.0278247,80.0161732,19.551,'2026-12-02 04:23:16');
/*!40000 ALTER TABLE `location_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `notifications` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `notification_code` varchar(20) NOT NULL,
  `user_id` int(11) NOT NULL,
  `title` varchar(150) NOT NULL,
  `message` text NOT NULL,
  `icon_type` varchar(30) NOT NULL DEFAULT 'heart',
  `action_route` varchar(100) DEFAULT NULL,
  `request_id` int(11) DEFAULT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `notification_code` (`notification_code`),
  KEY `request_id` (`request_id`),
  KEY `idx_notif_user_read` (`user_id`,`is_read`),
  KEY `idx_notif_created_at` (`created_at`),
  CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `notifications_ibfk_2` FOREIGN KEY (`request_id`) REFERENCES `blood_requests` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notifications`
--

LOCK TABLES `notifications` WRITE;
/*!40000 ALTER TABLE `notifications` DISABLE KEYS */;
INSERT INTO `notifications` VALUES (17,'nb_26_40_1796102873_',26,'Nearby Compatible A+ Donor','A compatible A+ donor (kaviya) is available 1 meters away.','radar','donor_map?donor_id=40&tier=500m',NULL,0,'2026-12-01 05:27:53'),(18,'nb_26_40_1796108096_',26,'Nearby Compatible A+ Donor','A compatible A+ donor (kaviya) is available 10 meters away.','radar','donor_map?donor_id=40&tier=500m',NULL,0,'2026-12-01 06:54:56'),(19,'nb_26_40_1796185183_',26,'Nearby Compatible A+ Donor','A compatible A+ donor (kaviya) is available 10 meters away.','radar','donor_map?donor_id=40&tier=500m',NULL,0,'2026-12-02 04:19:43');
/*!40000 ALTER TABLE `notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `otp_attempts`
--

DROP TABLE IF EXISTS `otp_attempts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `otp_attempts` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `identifier` varchar(120) NOT NULL,
  `attempt_type` varchar(40) NOT NULL,
  `attempts_count` int(11) NOT NULL DEFAULT 1,
  `last_attempt_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `blocked_until` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_otp_identifier` (`identifier`,`attempt_type`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `otp_attempts`
--

LOCK TABLES `otp_attempts` WRITE;
/*!40000 ALTER TABLE `otp_attempts` DISABLE KEYS */;
INSERT INTO `otp_attempts` VALUES (1,'172.23.176.207','send_otp',4,'2026-11-19 04:24:30',NULL),(4,'172.23.51.111','send_otp',3,'2026-11-19 05:09:25',NULL),(7,'127.0.0.1','send_otp',3,'2026-11-19 04:52:09',NULL),(9,'127.0.0.1','verify',6,'2026-11-19 04:54:21',NULL),(14,'172.23.51.111','login',1,'2026-11-19 08:03:42',NULL),(36,'172.23.50.140','login',1,'2026-11-30 05:00:00',NULL);
/*!40000 ALTER TABLE `otp_attempts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `request_donor_matches`
--

DROP TABLE IF EXISTS `request_donor_matches`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `request_donor_matches` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `request_id` int(11) NOT NULL,
  `donor_id` int(11) NOT NULL,
  `score` int(11) NOT NULL DEFAULT 0,
  `blood_score` int(11) NOT NULL DEFAULT 0,
  `distance_score` int(11) NOT NULL DEFAULT 0,
  `rest_score` int(11) NOT NULL DEFAULT 0,
  `reliability_score` int(11) NOT NULL DEFAULT 0,
  `distance_km` float NOT NULL DEFAULT 0,
  `reason` varchar(255) DEFAULT NULL,
  `notified` tinyint(1) NOT NULL DEFAULT 0,
  `notified_at` datetime DEFAULT NULL,
  `status` enum('PENDING','ACCEPTED','DECLINED','EXPIRED','SELECTED') DEFAULT 'PENDING',
  `response_time_seconds` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `transit_status` enum('ACCEPTED','PREPARING','TRAVELLING','REACHED_HOSPITAL','SCREENING','COMPLETED') DEFAULT 'ACCEPTED',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_req_donor` (`request_id`,`donor_id`),
  KEY `donor_id` (`donor_id`),
  KEY `idx_matches_score` (`score`),
  KEY `idx_matches_status` (`status`),
  CONSTRAINT `request_donor_matches_ibfk_1` FOREIGN KEY (`request_id`) REFERENCES `blood_requests` (`id`) ON DELETE CASCADE,
  CONSTRAINT `request_donor_matches_ibfk_2` FOREIGN KEY (`donor_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `request_donor_matches`
--

LOCK TABLES `request_donor_matches` WRITE;
/*!40000 ALTER TABLE `request_donor_matches` DISABLE KEYS */;
/*!40000 ALTER TABLE `request_donor_matches` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `request_timeline`
--

DROP TABLE IF EXISTS `request_timeline`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `request_timeline` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `request_id` int(11) NOT NULL,
  `stage` varchar(50) NOT NULL,
  `title` varchar(150) NOT NULL,
  `description` text DEFAULT NULL,
  `actor_id` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `actor_id` (`actor_id`),
  KEY `idx_timeline_req` (`request_id`,`created_at`),
  CONSTRAINT `request_timeline_ibfk_1` FOREIGN KEY (`request_id`) REFERENCES `blood_requests` (`id`) ON DELETE CASCADE,
  CONSTRAINT `request_timeline_ibfk_2` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=80 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `request_timeline`
--

LOCK TABLES `request_timeline` WRITE;
/*!40000 ALTER TABLE `request_timeline` DISABLE KEYS */;
INSERT INTO `request_timeline` VALUES (7,3,'CREATED','Request Created','2 units of B+ requested at Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:00:50'),(8,3,'BROADCASTED','Geofence Alert Dispatched (5 km)','Notified 0 verified nearby donors around Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:00:50'),(9,4,'CREATED','Request Created','2 units of B+ requested at Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:02:11'),(10,4,'BROADCASTED','Geofence Alert Dispatched (5 km)','Notified 0 verified nearby donors around Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:02:11'),(11,4,'DONOR_SELECTED','Donor Selected','Vijay Sethupathy was selected as the designated donor. Hospital: Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:02:44'),(12,5,'CREATED','Request Created','2 units of B+ requested at Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:13:30'),(13,5,'BROADCASTED','Geofence Alert Dispatched (5 km)','Notified 0 verified nearby donors around Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:13:30'),(14,5,'DONOR_SELECTED','Donor Selected','Vijay Sethupathy was selected as the designated donor. Hospital: Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:13:36'),(15,5,'BROADCASTED','Geofence Alert Dispatched (10 km)','Notified 1 verified nearby donors around Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:13:45'),(16,5,'BROADCASTED','Geofence Alert Dispatched (20 km)','Notified 3 verified nearby donors around Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:13:46'),(17,5,'BROADCASTED','Geofence Alert Dispatched (30 km)','Notified 0 verified nearby donors around Rajiv Gandhi Govt General Hospital Blood Bank.',4,'2026-11-20 04:13:47'),(18,6,'CREATED','Request Created','2 units of B+ requested at Nearest Hospital (Mevalurkuppam).',4,'2026-11-20 06:53:54'),(19,6,'BROADCASTED','Geofence Alert Dispatched (5 km)','Notified 0 verified nearby donors around Nearest Hospital (Mevalurkuppam).',4,'2026-11-20 06:53:54'),(20,6,'BROADCASTED','Geofence Alert Dispatched (10 km)','Notified 0 verified nearby donors around Nearest Hospital (Mevalurkuppam).',4,'2026-11-20 06:54:10'),(21,6,'BROADCASTED','Geofence Alert Dispatched (20 km)','Notified 1 verified nearby donors around Nearest Hospital (Mevalurkuppam).',4,'2026-11-20 06:54:11'),(22,6,'BROADCASTED','Geofence Alert Dispatched (30 km)','Notified 5 verified nearby donors around Nearest Hospital (Mevalurkuppam).',4,'2026-11-20 06:54:13'),(23,6,'BROADCASTED','Geofence Alert Dispatched (30 km)','Notified 0 verified nearby donors around Nearest Hospital (Mevalurkuppam).',4,'2026-11-20 06:54:14'),(24,7,'CREATED','Request Created','2 units of B+ requested at Saveetha Hospital (Poonamallee Urban Health Centre).',26,'2026-11-24 04:11:04'),(25,7,'BROADCASTED','Geofence Alert Dispatched (10 km)','Notified 0 verified nearby donors around Saveetha Hospital (Poonamallee Urban Health Centre).',26,'2026-11-24 04:11:04'),(26,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-25 06:51:25'),(28,7,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-25 06:51:42'),(29,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-25 06:51:45'),(30,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-25 06:51:55'),(31,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-25 06:51:57'),(32,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-25 06:51:58'),(40,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 02:51:05'),(41,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 02:51:08'),(45,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:37:37'),(46,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:37:39'),(47,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:37:40'),(48,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:37:45'),(49,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:37:47'),(50,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:37:49'),(51,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:37:50'),(52,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:37:51'),(53,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:37:52'),(54,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:39:38'),(55,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-11-26 03:39:40'),(57,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 03:15:48'),(58,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 03:15:49'),(59,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 03:15:50'),(61,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 03:28:36'),(62,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 03:28:37'),(63,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 03:28:39'),(64,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 03:28:41'),(68,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 04:12:13'),(69,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 04:12:15'),(70,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 04:12:17'),(71,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 04:12:20'),(72,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 04:12:22'),(75,6,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 04:24:21'),(76,3,'CANCELLED','Request Cancelled','The request was cancelled by the requester.',26,'2026-12-01 04:24:24');
/*!40000 ALTER TABLE `request_timeline` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sms_otp`
--

DROP TABLE IF EXISTS `sms_otp`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sms_otp` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `phone` varchar(25) NOT NULL,
  `otp_hash` varchar(255) NOT NULL,
  `expires_at` datetime NOT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `status` enum('pending','verified','expired') DEFAULT 'pending',
  `attempts` int(11) DEFAULT 0,
  `created_at` datetime DEFAULT current_timestamp(),
  `verified_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_phone_status` (`phone`,`status`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sms_otp`
--

LOCK TABLES `sms_otp` WRITE;
/*!40000 ALTER TABLE `sms_otp` DISABLE KEYS */;
INSERT INTO `sms_otp` VALUES (1,'9876543210','$2y$10$5lg6wl0YhS.nub15Zp7bvuHjhCSdlSkcTFmS5U6X.NS7kU9tidRfi','2026-11-18 04:48:57','::1','expired',0,'2026-11-18 09:13:57',NULL),(2,'9876543210','$2y$10$WpxRLKknbjwYpTf84fzrGeuwlAz4.iePTcCS73ZcZxCEtwCJRJttK','2026-11-19 04:52:47','172.23.176.207','expired',0,'2026-11-19 09:17:47',NULL),(3,'9876543210','$2y$10$N5/Uj.AJygR7EfHEoplPFuaYaRfJResI7RWEwSi0fybiPpHnO2sXy','2026-11-19 04:54:40','172.23.176.207','expired',0,'2026-11-19 09:19:40',NULL),(4,'9043738837','$2y$10$QgrxmMdWRErr9Rv/Gbdj5.tY2KOs5DgvKRd.34/KmXThhJgpPqAnC','2026-11-19 05:00:31','172.23.51.111','verified',0,'2026-11-19 09:25:31','2026-11-19 09:25:39'),(5,'9043738837','$2y$10$vaVPPXgCpstDqHIKwWP15.iwb2h112ydf.JKF3uFqaYSLQIPeoj8i','2026-11-19 05:01:24','172.23.51.111','verified',0,'2026-11-19 09:26:24','2026-11-19 09:26:28'),(6,'9876543210','$2y$10$10qhK0aYCFJS.BovvWs2BeNeuNmQjfkyhlNHLJh/V9ZpojxTnQYYe','2026-11-19 05:11:37','172.23.176.207','verified',0,'2026-11-19 09:36:37','2026-11-19 09:36:38'),(7,'9876543210','$2y$10$s0Eq1LoIvKS4EKzTpmQE.O9P5kvf/vsqYDaFNB57OOh9tMBlZWQUa','2026-11-19 05:13:12','172.23.176.207','verified',0,'2026-11-19 09:38:12','2026-11-19 09:38:12'),(8,'9876543210','$2y$10$mnBqnqJwQIycN07nRiwGPuXG4s6fjp8rDi0hgz57Bsv83rixWnD7C','2026-11-19 05:14:45','172.23.176.207','expired',0,'2026-11-19 09:39:45',NULL),(9,'9876543210','$2y$10$wArg7doi4MaZ9LTn085OmeIaeTzN//nQpqmvLAWQdTN3PsHbkFS02','2026-11-19 05:15:11','172.23.176.207','verified',0,'2026-11-19 09:40:11','2026-11-19 09:40:11'),(10,'9043738837','$2y$10$0wHUsrFnIv5H.szeJXY8OuhIUVu2V7.t9Lz0R9UeGT5OofxBSOBKO','2026-11-19 05:29:30','172.23.176.207','verified',0,'2026-11-19 09:54:30','2026-11-19 09:54:30'),(11,'9043738837','$2y$10$/LzCC228ruakz.idvlOv6.vemghvq9E1bfOj2T7R5V3p0v2zjS9X6','2026-11-19 05:30:58','172.23.51.111','verified',0,'2026-11-19 09:55:58','2026-11-19 09:56:01'),(12,'9876543210','$2y$10$OxJZ6SgoVXPZMfYSAAsFeOCKz/jUrH4iUsir843MOQW96wm.e99C.','2026-11-19 10:25:44','127.0.0.1','expired',0,'2026-11-19 10:20:44',NULL),(13,'9876543210','$2y$10$EvpGxqfEwvNwrT67V7ZgNO.3LL0NXzhekEYj953P8CGLJwAlSRaa.','2026-11-19 10:26:06','127.0.0.1','expired',0,'2026-11-19 10:21:06',NULL),(14,'9876543210','$2y$10$.yfInOWzbQzdcovPxo4ACOkzaVD0zhfK7H2NMxBhiymGruGigOjDm','2026-11-19 10:27:09','127.0.0.1','verified',0,'2026-11-19 10:22:09','2026-11-19 10:22:09'),(15,'9043738837','$2y$10$uJtWTEKyXm1yoJD7tyCIUeYrW2tT.X66HmQwRqIwuPp9SrkELlFK.','2026-11-19 10:40:32','172.23.51.111','verified',0,'2026-11-19 10:35:32','2026-11-19 10:35:35'),(16,'9043738837','$2y$10$YhgUiKRoQSDNjeFs8BIExOb17l3xVuWBHjJePo1oOh7ar44H59CsW','2026-11-19 10:41:04','172.23.51.111','verified',0,'2026-11-19 10:36:04','2026-11-19 10:36:09'),(17,'9043738837','$2y$10$Xtc/vlXXLMvygJhgx8cDWOc5dxE8ceVpGU0ocn2XpLh.KV/SwtRH.','2026-11-19 10:44:25','172.23.51.111','verified',0,'2026-11-19 10:39:25','2026-11-19 10:39:28'),(18,'+919043738837','$2y$10$LPBPOqh5IAoqz1g7FF/Sk.ZrER4nRzTnq1VaPV.F7GFso9q4Um0oG','2026-11-19 12:32:19','127.0.0.1','verified',1,'2026-11-19 12:27:19','2026-11-19 12:27:19'),(19,'+919043738837','$2y$10$VLiVIvl.GpKAz.c8y43gUugwhtfbdRBkudpNKEnJ2gmR/ryMQWMsu','2026-11-19 12:32:56','127.0.0.1','expired',1,'2026-11-19 12:27:56',NULL),(20,'+919876543210','$2y$10$iJ2d85Q8jCiUofIMheRtNOHOwfbS0.YU/7UTI2RUwDbiSNXvErRve','2026-11-19 12:37:21','127.0.0.1','verified',1,'2026-11-19 12:32:21','2026-11-19 12:33:16'),(21,'+919043738837','$2y$10$TKJiFejlQzPxZpQNCegLteMjtQN3lFtlIDHck9HoWeFaKQ9bAr3Du','2026-11-19 12:42:21','172.23.51.111','expired',0,'2026-11-19 12:37:21',NULL),(22,'+919043738837','$2y$10$km1rNuDz0mQB6nsYdlJayO6ROO9.i3.csVNWIbyC2B/CHqb5iDTRO','2026-11-19 12:43:03','172.23.51.111','expired',0,'2026-11-19 12:38:03',NULL),(23,'+919043738837','$2y$10$KM4wbR.w7Q8S.jMi4T7UjOreihoO3aQYPZgahWHM04QKcrJ4bu4HS','2026-11-19 13:02:54','172.23.51.111','expired',0,'2026-11-19 12:57:54',NULL),(24,'+918807882251','$2y$10$83GoWzLVSgcqmREHtptKteqLuZbPnaYIXBjCNNL5rjyaDTVG4gzMW','2026-11-19 13:12:44','172.23.49.91','pending',0,'2026-11-19 13:07:44',NULL),(25,'+919043738837','$2y$10$hDinen4ZGbwL93.cfXKOO.WF6BoW0Zu5OuwrtpSbTU7owyBU/ts6m','2026-11-19 13:20:37','172.23.51.111','pending',0,'2026-11-19 13:15:37',NULL);
/*!40000 ALTER TABLE `sms_otp` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `firebase_uid` varchar(128) DEFAULT NULL,
  `full_name` varchar(120) NOT NULL,
  `email` varchar(120) DEFAULT NULL,
  `phone` varchar(25) DEFAULT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  `blood_group` varchar(5) NOT NULL DEFAULT 'O+',
  `age` int(11) NOT NULL DEFAULT 25,
  `date_of_birth` date DEFAULT NULL,
  `gender` enum('Male','Female','Other') NOT NULL DEFAULT 'Other',
  `area_id` int(11) DEFAULT NULL,
  `area_name` varchar(150) NOT NULL DEFAULT 'Indiranagar, Bengaluru',
  `current_role` enum('Donor','Recipient') NOT NULL DEFAULT 'Recipient',
  `is_available` tinyint(1) NOT NULL DEFAULT 1,
  `lat` decimal(10,7) DEFAULT NULL,
  `lng` decimal(10,7) DEFAULT NULL,
  `location_accuracy` float DEFAULT NULL,
  `location_updated_at` datetime DEFAULT NULL,
  `last_donation_date` date DEFAULT NULL,
  `fcm_token` varchar(255) DEFAULT NULL,
  `notification_permission` enum('granted','denied','prompt') DEFAULT 'prompt',
  `location_permission` enum('granted','denied','prompt') DEFAULT 'prompt',
  `background_location_permission` enum('granted','denied','prompt') DEFAULT 'prompt',
  `avatar_url` varchar(255) DEFAULT NULL,
  `show_phone` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `is_demo` tinyint(1) DEFAULT 0,
  `is_location_sharing_enabled` tinyint(1) DEFAULT 1,
  `is_online` tinyint(1) DEFAULT 1,
  `emergency_notifications_enabled` tinyint(1) DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `firebase_uid` (`firebase_uid`),
  UNIQUE KEY `email` (`email`),
  KEY `area_id` (`area_id`),
  KEY `idx_users_blood_group` (`blood_group`),
  KEY `idx_users_role` (`current_role`),
  KEY `idx_users_coords` (`lat`,`lng`),
  KEY `idx_users_availability` (`is_available`),
  KEY `idx_users_created_at` (`created_at`),
  KEY `idx_users_location` (`lat`,`lng`),
  KEY `idx_users_phone` (`phone`),
  CONSTRAINT `users_ibfk_1` FOREIGN KEY (`area_id`) REFERENCES `areas` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=71 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,NULL,'New User',NULL,'9876543210',NULL,'O+',25,NULL,'Other',NULL,'Chennai, Tamil Nadu','Recipient',1,12.9784000,77.6408000,NULL,NULL,NULL,NULL,'prompt','prompt','prompt',NULL,1,'2026-11-19 04:10:11','2026-11-20 06:41:27',0,1,1,1),(2,NULL,'New User',NULL,'9043738837',NULL,'O+',25,NULL,'Other',NULL,'Chennai, Tamil Nadu','Recipient',1,12.9784000,77.6408000,NULL,NULL,NULL,NULL,'prompt','prompt','prompt',NULL,1,'2026-11-19 04:24:30','2026-11-20 06:41:27',0,1,1,1),(3,NULL,'Test User','testuser99@example.com',NULL,'$2y$10$0GPXn9ouHYAp9htV2mi68uRU3JS91CkO6tpy4b571/pE0LMZleSTu','O+',25,NULL,'Other',NULL,'Chennai, Tamil Nadu','Recipient',1,12.9784000,77.6408000,NULL,NULL,NULL,NULL,'prompt','prompt','prompt',NULL,1,'2026-11-19 07:54:07','2026-11-20 06:41:27',0,1,1,1),(4,NULL,'pavithra','pavi89836@gmail.com','','$2y$10$Rp5XKtA2CJeYDw22O2PooefLkHzc0PPdT3/gTOIyEYY1ieX.HdCle','B+',25,NULL,'Other',NULL,'thambaram','Recipient',1,13.0278550,80.0162038,100,'2026-11-20 12:22:43',NULL,NULL,'prompt','prompt','prompt',NULL,1,'2026-11-19 08:03:51','2026-11-20 07:01:10',0,1,1,1),(26,NULL,'pavithra','pavi29@gmail.com','9043738837','$2y$10$pM2cpzgyIOV1xn4i9Hf4heSNwgB5NCyR8ZLLAYkq8REDc96AXbO6q','B+',22,NULL,'Female',NULL,'Chennai, Tamil Nadu','Recipient',1,13.0278247,80.0161732,19.551,'2026-12-02 09:53:16',NULL,NULL,'prompt','prompt','prompt',NULL,1,'2026-11-23 03:37:50','2026-12-02 04:23:16',0,1,1,1),(29,NULL,'kevina','kevi123@gmail.com',NULL,'$2y$10$Njsb5h1y2MmxRsajmqlzrOhNqiEoBibrGKs0lqvUd5vIk.as/MlD.','O+',25,NULL,'Other',NULL,'Chennai, Tamil Nadu','Donor',1,13.0827000,80.2707000,NULL,NULL,NULL,NULL,'prompt','prompt','prompt',NULL,1,'2026-11-27 05:19:04','2026-11-27 05:19:04',0,1,1,1),(34,NULL,'rithish','rithish123@gmail.com',NULL,'$2y$10$vNulJXk982teitfnpAoNUuTIgUN1zvGb3naYiPOF73Nph0A.mJznW','O+',25,NULL,'Other',NULL,'Chennai, Tamil Nadu','Donor',1,13.0827000,80.2707000,NULL,NULL,NULL,NULL,'prompt','prompt','prompt',NULL,1,'2026-11-27 07:13:48','2026-11-27 07:13:48',0,1,1,1),(40,NULL,'kaviya','kaviya123@gmail.com','7845048573','$2y$10$Czijb3yVekL/ZeSK8oKJUOA9NPQ/aR8kBGucfTHEOv43linu6jAQS','A+',19,NULL,'Female',NULL,'Chennai, Tamil Nadu','Donor',1,13.0278445,80.0162254,13.857,'2026-11-30 13:21:52',NULL,NULL,'prompt','prompt','prompt',NULL,1,'2026-11-30 03:46:45','2026-12-01 07:15:59',0,1,1,1),(44,NULL,'rithi','rithishk1011@gmail.com',NULL,'$2y$10$xjDByv3tNMif79icBEjHkOeYh.v5v3sssEg5IogHYw7/w6c/IEpbS','O+',25,NULL,'Other',NULL,'Chennai, Tamil Nadu','Recipient',1,13.0278813,80.0162819,13.978,'2026-11-30 10:31:48',NULL,NULL,'prompt','prompt','prompt',NULL,1,'2026-11-30 05:00:21','2026-11-30 05:01:48',0,1,1,1);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-04 13:47:13
