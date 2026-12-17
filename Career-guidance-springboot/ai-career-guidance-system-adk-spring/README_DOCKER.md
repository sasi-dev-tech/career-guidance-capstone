
# Docker Run

docker build -t ai-career-guidance .
docker run -p 8080:8080 ai-career-guidance

With Gemini:
docker run -p 8080:8080 -e GEMINI_API_KEY="KEY" ai-career-guidance

Compose:
docker compose up --build

## Deploying on Render

Create a **Docker** web service and set its Root Directory to
`Career-guidance-springboot/ai-career-guidance-system-adk-spring`. Render supplies
the `PORT` environment variable; the application listens on that port (or 8080
when running locally). Add `GEMINI_API_KEY` in the Render service's environment
variables if you want to use Gemini; without it, the app uses its mock client.
