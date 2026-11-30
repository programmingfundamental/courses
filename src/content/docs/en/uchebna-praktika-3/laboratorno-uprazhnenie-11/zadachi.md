---
title: Tasks
taskPage: true
sidebar:
  label: Tasks
  order: 100
---


### Business Case – Extending the Service Request Management System

The existing service request management system is to be extended with functionality for submitting and processing complaints regarding completed services.

A customer can submit a complaint regarding a completed service by specifying the reason for the complaint and providing a description of the identified problem.

A complaint can only be submitted if the following conditions are met:

- the service request has the `COMPLETED` status;
  
- the type of service performed allows complaints to be submitted;
  
- the specified time limit for submitting a complaint after service completion has not expired.

Complaint eligibility and the submission time limit may depend on the type of service performed. The specific rules are to be defined and justified during the analysis of the business case and the existing application.

A newly submitted complaint initially has the `SUBMITTED` status.

After being reviewed, the complaint may be:

- approved – `APPROVED`;
  
- rejected – `REJECTED`.

When a complaint is approved, a resolution method must be specified:

- performing the service again at no additional cost;
  
- reducing the price of the completed service.

The system records the decision, but implementation of the process for carrying out the resolution is not required.

A complaint remains active while its status is `SUBMITTED`. The expiration of the complaint submission period does not change the status of an already submitted complaint.

A new complaint must not be submitted for the same service request if an active complaint already exists for that request.

Once approved or rejected, a complaint is considered closed and cannot be modified. A new complaint may be submitted for the same service request if the complaint submission conditions are met.

The system must allow submitted complaints and information about their associated service requests to be viewed.

The addition of the new functionality must not disrupt existing business rules and business processes that are unaffected by the new requirements.

### Analysis and Design

Before implementation begins, the current state of the application, the specified business case, and the relationship between the new functionality and the existing domain model and business processes must be analyzed.

It must be determined whether the existing model and application structure support the addition of the new functionality and what preliminary changes are necessary.

Based on the analysis, a strategy for extending the application and working with the AI assistant must be defined.

The following aspects must be determined independently:

- decomposition of the task into separate stages;
  
- the project context required for individual tasks;
  
- the scope of individual changes and the affected components;
  
- the need to modify the existing code before adding the new functionality;
  
- the approach to evaluating and validating AI-generated suggestions;
  
- the approach to independently verifying the implemented behavior.

During analysis and design, the required extensions to the domain model, business rules and validations, states and permitted state transitions, necessary REST operations, and responsibilities of the main components must be clarified.

The impact of the planned changes on the existing functionality and automated tests must be analyzed.

The order in which these tasks are addressed, the required context, and the approach to interacting with the AI assistant are not specified in advance.

The suggestions received must be evaluated against the specified business case and the existing application before being incorporated into the project. Functionality, roles, states, dependencies, or infrastructure that are not derived from the requirements must not be added automatically.

When the available information is insufficient to determine an unambiguous solution, a distinction must be made between information that follows directly from the requirements, missing information, and assumptions made.

If an unsuitable or incomplete result is obtained, the strategy for working with the AI assistant may be adjusted according to the identified cause and the current state of the project.

### Documentation of the Engineering Process

An `AI_WORKLOG.md` file must be created in the root directory of the project.

The file is maintained throughout the development process and contains brief documentation of key interactions with the AI assistant and the engineering decisions made.

Not every interaction with the AI assistant needs to be documented, and a complete transcript of the conversations is not required. Only cases that are significant to the development of the project should be documented, such as:

- an important decision or change regarding the context used;
  
- an identified problem or limitation in the existing implementation;
  
- a decision to modify the existing model, structure, or business logic;
  
- an AI-generated suggestion that was accepted, corrected, or rejected;
  
- an identified assumption or missing information;
  
- an unsuitable or incorrect suggestion;
  
- a problem that led to a change in the initial approach;
  
- a choice between alternative solutions;
  
- significant verification of a generated solution.

The initially selected strategy must be briefly described at the beginning of the file:

```text
# AI Worklog

## Initial Strategy

A brief description of:
- the current state of the application and the identified
  changes required;
- the way the task has been decomposed into separate parts;
- the approach to selecting the necessary context;
- the approach to evaluating AI-generated suggestions;
- the approach to verifying the implemented behavior.
```

The following structure may be used for selected key interactions:

```text
## [Short Task Title]

### Objective
What problem needed to be solved?

### Provided Context
What information or files were used and why?

### Main Prompt
The main prompt or its essential part.

### Result and Decision
What did the AI suggest?
What was accepted, corrected, or rejected and why?

### Verification
How was the accepted solution verified?
```

When an encountered problem has led to a significant change in strategy, the following section should be added to the corresponding entry:

```text
### Problem and Change in Approach

What problem was identified?
How was its cause determined?
What was changed in the approach?
What was the result after the change?
```

This section is used only when a significant change in the approach has actually occurred.

*AI_WORKLOG.md is not assessed based on the number of documented interactions or prompts used.* Its purpose is to demonstrate key engineering decisions and the evolution of the strategy for working with the AI assistant.

### Implementation

Based on the analysis and design, the existing Spring Boot application is to be extended with functionality for managing complaints regarding completed services.

The necessary changes to the existing application identified during analysis and design must be implemented.

Throughout the development process, it must be independently determined which tasks require the use of the AI assistant, what project context is necessary, and how the suggestions and generated solutions are to be verified.

The implemented behavior must be verified independently of the assessment or explanation provided by the AI assistant. If necessary, the strategy must be adjusted according to the results obtained, and significant changes and their reasons must be documented in `AI_WORKLOG.md`.

The extended application must implement at least the following:

- the necessary extensions to the domain model and persistence layer;
  
- submission and viewing of complaints regarding completed services;
  
- validation of the service request status when submitting a complaint;
  
- validation of complaint eligibility based on the type of service performed;
  
- validation of the complaint submission time limit;
  
- prevention of multiple active complaints for the same service request;
  
- approval and rejection of complaints;
  
- specification of the resolution method for an approved complaint;
  
- control of permitted complaint state transitions;
  
- input data validation;
  
- appropriate handling of invalid business operations;
  
- a REST API for the new functionality.

Existing components may be restructured where necessary, provided that previously implemented business behavior unaffected by the new requirements is preserved.

H2 may continue to be used during Lab Exercise 11.

Extending the existing user interface with the new functionality is not required during Lab Exercise 11.

### Verification of the Developed Solution

During development and after implementing the new functionality, appropriate methods for verifying the developed solution must be determined independently.

The verification process must establish whether the implemented behavior complies with the specified business case, including whether:

- a complaint can only be created for an existing service request with the `COMPLETED` status;
  
- complaint submission restrictions based on the service type are applied correctly;
  
- the complaint submission time limit is applied correctly;
  
- expiration of the complaint submission period does not change the status of an already submitted complaint;
  
- no more than one active complaint can exist for the same service request;
  
- a new complaint can be submitted after a previous complaint has been closed only if the necessary conditions are met;
  
- permitted complaint state transitions are properly controlled;
  
- a resolution method is specified when a complaint is approved;
  
- a closed complaint cannot be modified;
  
- invalid input data and prohibited business operations are handled appropriately;
  
- the REST API is consistent with the implemented model and business process.

The impact of the implemented changes on the existing automated tests must be analyzed. The need to adapt and extend these tests must be determined independently.

Both the correctness of the new functionality and the preservation of existing business behavior unaffected by the new requirements must be verified.

The verification approach is not specified in advance. The selection of appropriate verification methods is part of the independent development strategy.

Significant verification activities and results that have influenced an engineering decision or the strategy for working with the AI assistant must be documented in `AI_WORKLOG.md`.
