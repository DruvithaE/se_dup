# Project 2 Report

# 2. Transforming Feeds
Each new blog entry posted should go through filters and pre-processing steps. Since we want to add/remove steps without affecting the remaining process, we should have a processing pipeline that each new blog entry goes through.  
We have created a class `EntryProcessingPipeline` that has an array of the processing steps, it provides functionality - addStep to add a preprocessing step, and process which processes the entry through that step.  
To use this pipeline, an additional `EntryProcessingStep` interface has been created which enforces each step to process with `WeblogEntry` as input.  
The idea is to use these to implement these steps (in order):  
* Profanity detection: It acts as a filter to censor (replace with ****) profanity words.
* Ads Detection: If the algorithm classifies an entry as an ad, it will be not be published, till the admin of teh weblog publishes it.
* Text summarization: If the entry content crosses the number of words limit (300 words in this case), then it will be replaced by a summarized version of the content under word limit.

Details on these features are in following sections.

## Profanity detection and censorship:
It replaces the text,summary and title of the blog entry if it contains words in the `profanitywords.txt` located at `app\src\main\resources\profanitywords.txt` with `****`. It uses regex to isolate whole words (along with case sensitive robustness). This checking logic happens at `app\src\main\java\org\apache\roller\weblogger\util\ProfanityChecker.java` where `ProfanityChecker` class' method `censorProfanityWords(String text)` returns the input text after replacement. It is based on static rules.
Limitations:
* To identify similar words (like damn replaced with damnnnn or d@mn), stronger regex and updation of profanitywords.txt is required.
* It is merely banned words censorship, doesn't censor unwanted political propaganda or offensive text (probably need to use LLM for that).

Working demo: <video controls src="project2_readme_images\ProfanityCheckerDemo.mp4" title="Title"></video>

