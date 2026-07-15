---
marp: true
paginate: true
theme: default
size: 16:9
style: |
  section {
    background: #ffffff;
    color: #33383D;
    font-family: "Segoe UI", Helvetica, Arial, sans-serif;
    font-size: 26px;
    padding: 56px 68px;
    line-height: 1.45;
  }
  h1 {
    color: #1F4E79;
    font-size: 52px;
    margin: 0 0 10px 0;
  }
  h2 {
    color: #1F4E79;
    font-size: 38px;
    border-bottom: 3px solid #2E75B6;
    padding-bottom: 8px;
    margin: 0 0 24px 0;
  }
  h3 {
    color: #2E75B6;
    font-size: 24px;
    font-weight: 600;
    margin: 0 0 6px 0;
  }
  strong { color: #2E75B6; }
  a { color: #2E75B6; text-decoration: none; }
  ul { margin-top: 6px; }
  li { margin-bottom: 10px; }
  .thread {
    color: #1F4E79;
    font-weight: 600;
    margin-top: 18px;
  }
  section::after {
    color: #9AA5AE;
    font-size: 16px;
  }
  section.title {
    display: flex;
    flex-direction: column;
    justify-content: center;
  }
  section.title h1 { font-size: 60px; margin-bottom: 4px; }
  section.title h3 { font-size: 28px; color: #2E75B6; margin-bottom: 28px; }
  section.title ul { list-style: none; padding: 0; font-size: 24px; }
  section.title li { margin-bottom: 6px; color: #33383D; }
  .arch {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
    margin-top: 26px;
    flex-wrap: wrap;
  }
  .box {
    border: 2px solid #1F4E79;
    border-radius: 8px;
    padding: 12px 16px;
    color: #1F4E79;
    font-weight: 600;
    font-size: 21px;
    text-align: center;
    background: #F3F8FD;
  }
  .box.db { background: #1F4E79; color: #ffffff; border-color: #1F4E79; }
  .box.flyway { border-style: dashed; border-color: #2E75B6; color: #2E75B6; background: #ffffff; }
  .arrow { color: #2E75B6; font-weight: 700; font-size: 22px; }
  .cap { color: #6B7681; font-size: 18px; margin-left: 10px; }
---

<!-- _class: title -->

# Aiman Hakim Zahari

### Full Stack Software Engineer

- 013-2229934
- aimanzahar1998@gmail.com
- github.com/aiman-hakim-zahari

<!--
Good morning, thank you for the time. I am Aiman, a full stack engineer applying for the Full Stack Developer role. In the next few minutes I want to show you three things: how quickly I take over unfamiliar systems, how I use AI as a verified advantage rather than a crutch, and a concrete plan for ramping onto your C sharp, Angular, and Oracle stack. Keep me honest on time and stop me with questions whenever you like.
-->

---

## Three chapters, one thread

- Intel: CPU circuit design, Tcl and Bash automation
- Altera: 3 years of production Java on Quartus Platform Designer
- Allocate Space: full stack TypeScript, 39 merged PRs in 4 months

<p class="thread">The thread: I get dropped into large unfamiliar systems and become productive fast.</p>

<!--
I started at Intel doing CPU circuit design, where I automated the tedious parts with Tcl and Bash. At Altera I spent three years writing production Java on Quartus Platform Designer, a large scale internal developer platform, debugging across Java, C plus plus, and Tcl. Then at Allocate Space I moved into full stack TypeScript and merged 39 pull requests in four months. The common thread across all three is the thing your role needs most: I join big systems I did not write and get productive quickly, without hand holding.
-->

---

## Taking over a monorepo

- Joined a six app pnpm and Turborepo monorepo
- Found thousands of lines of duplicated forms, templates, and responses
- Extracted a shared, app agnostic views package behind an adapter
- Reduced routes to thin data fetching containers
- Built a cross database deletion cascade on Redis and BullMQ

<!--
Here is a concrete example of taking over a codebase. Allocate Space ran a six app monorepo on pnpm and Turborepo. The forms, templates, and response handling had been copied across apps, thousands of lines of near duplicate code, which meant every change had to be made many times. I extracted a single app agnostic views package and put an adapter pattern in front of it, so each app supplies its own data while sharing one implementation. The routes then shrank to thin data fetching containers. I also built a cross database deletion cascade using Redis and BullMQ workers, ordered so that a partial failure is safely retriable rather than leaving orphaned data. The point for you: I do not just add features, I make messy systems smaller and safer.
-->

---

## Live project: Feature Flag Service

- Spring Boot 3, Java 21, JPA and Hibernate, MySQL 8, Flyway
- REST API with deterministic percentage rollout, stable per user
- JUnit, Mockito, MockMvc: 29 tests, no database required
- Multi stage Docker build, Compose for app and MySQL

<div class="arch">
  <div class="box">REST Controller</div>
  <div class="arrow">-&gt;</div>
  <div class="box">Service</div>
  <div class="arrow">-&gt;</div>
  <div class="box">Repository</div>
  <div class="arrow">-&gt;</div>
  <div class="box db">MySQL 8</div>
</div>
<div class="arch">
  <div class="box flyway">Flyway migrations</div>
  <span class="cap">run on startup, schema then validated by Hibernate</span>
</div>

<!--
This is a service I built and can defend end to end. It is a feature flag API on Spring Boot 3 and Java 21, with JPA and Hibernate over MySQL 8, and Flyway owning the schema. The interesting part is the rollout logic: for a partial rollout I hash the user id together with the flag key and bucket it into 0 to 99, so the same user always gets the same answer and widening a rollout never flips someone back out. It has 29 tests across JUnit, Mockito, and MockMvc that run with no database, and it ships as a multi stage Docker build with a Compose stack. The architecture is deliberately boring: controller to service to repository to MySQL, with Flyway migrating on startup and Hibernate validating the mapping against that schema. Boring is a compliment in production.
-->

---

## AI as an engineering advantage

- Daily driver: Claude Code and Cursor, agentic coding with MCP servers
- The rule: AI drafts, I verify
- This service was AI assisted, then I verified every branch and the bucketing
- Built a RAG Q and A platform: FastAPI, pgvector, LangChain, Ollama
- Measured it with RAGAS against a golden set to cut hallucination

<!--
AI is a real part of how I work, but the discipline matters more than the tool. My daily drivers are Claude Code and Cursor, using agentic coding and MCP servers to move fast. My rule is simple: AI drafts, I verify. The feature flag service is a good example. It was AI assisted, but I personally checked every evaluation branch and proved the bucketing is deterministic before trusting it. Going deeper, I built a retrieval augmented question and answer platform on FastAPI, pgvector, LangChain, and Ollama, and I evaluated it with RAGAS metrics: faithfulness, answer relevancy, and context precision and recall, scored against a golden question and answer set. In other words I built tooling to catch the AI being wrong and to measure hallucination down. That is exactly the AI native but verified approach your role asks for.
-->

---

## Ramp plan for the ABOD stack

- Angular: deep TypeScript already; RxJS is the new piece, started
- C sharp and .NET: production Java maps directly; ASP.NET Core workshop done
- Azure: AWS CI/CD and Docker experience carries over
- Oracle: fluent SQL fundamentals across Postgres and MySQL

<!--
Let me be direct about the stack gap and how I close it, framed as a ramp rather than a wish list. Angular: I already write deep TypeScript, and my React work on components, forms, and API integration transfers cleanly; the genuinely new piece is RxJS, and I have already started on it. C sharp and dot NET: my production Java experience maps almost one to one, I have completed an ASP.NET Core workshop and C sharp training, and the Spring Boot to ASP.NET Core mapping is well understood. Azure: I have AWS CI/CD and Docker experience, and the cloud concepts carry over. Oracle: my SQL fundamentals are strong across Postgres and MySQL, including indexing and migrations, so Oracle is dialect learning, not starting from zero. My honest estimate is days to useful, not months.
-->

---

## What you get

- Ownership without supervision, end to end feature delivery
- Reviewed 28 pull requests from other engineers
- Comfort with messy legacy systems
- Honest communication about tradeoffs and risk
- Immediate availability

<!--
To summarize what you actually get by hiring me. Ownership without supervision: I have delivered features end to end on a remote team and I do not need to be managed task by task. I also reviewed 28 pull requests from other engineers, so I raise the quality around me, not just my own output. I am comfortable in messy legacy systems, which is most real consulting work. I communicate honestly about tradeoffs and risk rather than hiding them. And I am available immediately. For a small consultancy where each engineer carries real weight, that combination is the point.
-->

---

## Thank you

Questions I would love to ask you:

- Your Insurance Sales Portal and Resource Planning System: where next?
- How do teams split across client projects day to day?
- How do you want AI adoption to evolve inside the team?

<!--
Thank you for hearing me out. I have a few questions I am genuinely curious about. First, your own products, the Insurance Sales Portal and the Resource Planning System: where are they heading, and would I be contributing to them alongside client work? Second, how do your teams split across client projects day to day, and how much end to end ownership does one engineer typically carry? And third, since AI native development is part of the role, how do you want AI adoption to evolve inside the team over the next year? I would be glad to go deeper on any part of what I showed.
-->
