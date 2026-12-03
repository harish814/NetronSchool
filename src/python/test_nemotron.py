
from openai import OpenAI
import os

client = OpenAI(
    base_url="https://integrate.api.nvidia.com/v1",
    api_key=os.environ["NVIDIA_API_KEY"]
)

print("Connecting to NVIDIA Nemotron...")

response = client.chat.completions.create(
    model="nvidia/nemotron-3-ultra-550b-a55b",
    messages=[
        {
            "role": "user",
            "content": "Hello Nemotron! Can you help me build a professional school website using Java Spring Boot and React?"
        }
    ],
    max_tokens=500
)

print("\nNemotron response:")
print(response.choices[0].message.content)
