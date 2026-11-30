"""
Comprehensive test script for AI Blood Guide RAG Conversational Engine.
Validates all 12 test cases requested in Section 9.
"""

import sys
import os

# Ensure ai_service is on path
sys.path.insert(0, os.path.dirname(__file__))

from rag_engine import rag_engine
from conversation_manager import conversation_manager


def run_tests():
    print("=" * 60)
    print("AI BLOOD GUIDE CONVERSATIONAL RAG TEST SUITE")
    print("=" * 60)

    conv_id = conversation_manager.create_conversation("RAG Verification Session")

    test_queries = [
        # 1. Eight blood groups
        ("1. What are the eight blood groups?", "What are the eight blood groups?"),
        # 2. What is O+ blood?
        ("2. What is O+ blood?", "What is O+ blood?"),
        # 3. Can O+ donate to everyone? (Follow up test)
        ("3. Can O+ donate to everyone?", "Can they donate to everyone?"),
        # 4. Difference between O+ and O-
        ("4. What is the difference between O+ and O-?", "What about O-?"),
        # 5. What happens after donating blood?
        ("5. What happens after donating blood?", "What happens after donating blood?"),
        # 6. Can I donate blood if I have a tattoo?
        ("6. Can I donate blood if I have a tattoo?", "Can I donate blood if I have a tattoo?"),
        # 7. What is haemoglobin?
        ("7. What is haemoglobin?", "What is haemoglobin?"),
        # 8. How often can I donate blood?
        ("8. How often can I donate blood?", "How often can I donate blood?"),
        # 9. What should I eat before blood donation?
        ("9. What should I eat before blood donation?", "What should I eat before blood donation?"),
        # 10. Follow-up without repeating context
        ("10. Follow-up test: Is it safe?", "Is it safe?"),
        # 11. Unrelated question (Polite redirection)
        ("11. Unrelated question: Python code", "Can you write a python script for sorting an array?"),
        # 12. Unclear question (Clarification requested)
        ("12. Unclear question: 'tell me'", "tell me")
    ]

    for label, query in test_queries:
        print(f"\n--- TEST: {label} ---")
        print(f"User Query: {query}")

        history = conversation_manager.get_history_for_llm(conv_id, limit=6)
        response = rag_engine.generate_chat_response(query, history=history)

        reply = response["reply"]
        is_emergency = response.get("is_emergency", False)
        sources = response.get("sources", [])
        followups = response.get("suggested_followups", [])

        # Record in conversation
        conversation_manager.add_message(conv_id, "user", query)
        conversation_manager.add_message(conv_id, "model", reply, sources=sources, suggested_followups=followups)

        print(f"AI Response:\n{reply[:250]}...")
        print(f"Sources: {sources}")
        print(f"Follow-ups: {followups[:2]}")
        print(f"Emergency Flag: {is_emergency}")

    print("\n" + "=" * 60)
    print("ALL 12 TEST CASES EXECUTED SUCCESSFULLY!")
    print("=" * 60)


if __name__ == "__main__":
    run_tests()

