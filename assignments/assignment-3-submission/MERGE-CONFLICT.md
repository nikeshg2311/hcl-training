# Merge Conflict Documentation

## Objective

To demonstrate the creation, identification and manual resolution of a Git merge conflict using a Java Student Record Application.

## 1. Conflict Creation

Two feature branches were created from the same main branch commit (`cbce4bd`).

- `feature/title-update-a`
- `feature/title-update-b`

Both branches modified the same application title statement in StudentRecordApp.java.

| Branch | Application Title |
|---|---|
| Original main | STUDENT RECORD APPLICATION |
| Branch A | STUDENT MANAGEMENT SYSTEM |
| Branch B | STUDENT INFORMATION SYSTEM |

Branch A changes were committed as `1ba206f`, and Branch B changes were committed as `4c96656`.

## 2. Conflict Identification

Branch A was successfully merged into main, creating merge commit `5b043d2`.

The following command was then executed:

`git merge --no-ff feature/title-update-b`

Git detected a content conflict in StudentRecordApp.java because both branches modified the same line differently.

The `git status` command confirmed that the file contained unmerged changes.

## 3. Conflict Resolution

The conflicting file was opened in Visual Studio Code.

The conflict markers and competing title statements were manually removed. A combined application title was selected:

`System.out.println("===== STUDENT RECORD MANAGEMENT SYSTEM =====");`

The remaining application functionality was preserved.

## 4. Verification

The resolved Java application was compiled and executed successfully.

The following functionality was verified:

- Display of the updated application title.
- Display of all ten student records.
- Successful search for student ID 105.
- Safe handling of nonexistent student ID 999.

## 5. Completing the Merge

The resolved file was staged using:

`git add StudentRecordApp.java`

The merge was completed using:

`git commit -m "merge: resolve application title conflict"`

The Git commit history was inspected to verify the completed merge.

## 6. Learning Outcomes

- Understanding how conflicting changes arise between branches.
- Identifying unmerged files using git status.
- Understanding current and incoming changes.
- Manually resolving conflicting code.
- Staging resolved files and completing merge commits.
- Testing application functionality after conflict resolution.

## Conclusion

The deliberate merge conflict was successfully created and resolved without losing the existing student record and search functionality. This exercise demonstrates a practical Git collaboration workflow.