package filters;

import enums.PostStatus;
import enums.Role;
import model.Post;
import model.User;

public final class PostAuthorizationPolicyTest {

    private static int assertions;

    private PostAuthorizationPolicyTest() {
    }

    public static void main(String[] args) {
        User candidateA = user("candidate-a", Role.CANDIDATE);
        User candidateB = user("candidate-b", Role.CANDIDATE);
        User admin = user("admin", Role.SYSTEM_ADMIN);

        Post privatePostOfA = post(candidateA, PostStatus.PENDING);
        Post privatePostOfB = post(candidateB, PostStatus.REJECT);
        Post publicPostOfB = post(candidateB, PostStatus.APPROVE);

        expect(true, PostAuthorizationPolicy.isOwner(
                privatePostOfA, candidateA), "A owns A's post");
        expect(false, PostAuthorizationPolicy.isOwner(
                privatePostOfB, candidateA), "A does not own B's post");

        expect(true, PostAuthorizationPolicy.canView(
                privatePostOfA, candidateA), "A views A's private post");
        expect(false, PostAuthorizationPolicy.canView(
                privatePostOfB, candidateA), "A cannot view B's private post");
        expect(true, PostAuthorizationPolicy.canView(
                publicPostOfB, candidateA), "A views B's approved public post");

        expect(true, PostAuthorizationPolicy.canManage(
                privatePostOfA, candidateA), "A edits/deletes A's post");
        expect(false, PostAuthorizationPolicy.canManage(
                privatePostOfB, candidateA), "A cannot edit/delete B's private post");
        expect(false, PostAuthorizationPolicy.canManage(
                publicPostOfB, candidateA), "A cannot edit/delete B's public post");

        expect(true, PostAuthorizationPolicy.canManage(
                privatePostOfB, admin), "Admin can manage B's post");
        expect(false, PostAuthorizationPolicy.canManage(
                null, candidateA), "Missing post cannot be managed");
        expect(false, PostAuthorizationPolicy.canManage(
                privatePostOfA, null), "Guest cannot manage a post");

        testAccessDeniedNavigation();

        System.out.println("Post ownership policy: " + assertions
                + " assertions passed.");
    }

    private static void testAccessDeniedNavigation() {
        String candidateList = "/app/blog?mine=1";
        String recruiterList = "/app/recruiter/blog?mine=1";

        expect(candidateList, AccessDeniedNavigationPolicy.resolveBackUrl(
                "/app/blog/detail?postId=post-b",
                candidateList,
                "/app/blog/detail?postId=post-b",
                "/app/home"), "Candidate denied post detail returns to list");
        expect(candidateList, AccessDeniedNavigationPolicy.resolveBackUrl(
                "/app/blog/edit?postId=post-b",
                candidateList,
                "/app/blog/edit?postId=post-b",
                "/app/home"), "Candidate denied post edit returns to list");
        expect(candidateList, AccessDeniedNavigationPolicy.resolveBackUrl(
                "/app/blog/update",
                candidateList,
                "/app/blog/edit?postId=post-b",
                "/app/home"), "Candidate denied post update returns to list");
        expect(candidateList, AccessDeniedNavigationPolicy.resolveBackUrl(
                "/app/blog/delete",
                candidateList,
                "/app/blog/detail?postId=post-b",
                "/app/home"), "Candidate denied post delete returns to list");
        expect(recruiterList, AccessDeniedNavigationPolicy.resolveBackUrl(
                "/app/recruiter/blog/form",
                recruiterList,
                "/app/recruiter/blog/form?postId=post-b",
                "/app/recruiter/dashboard"),
                "Recruiter denied post action returns to recruiter list");
        expect("/app/home", AccessDeniedNavigationPolicy.resolveBackUrl(
                "/app/blog/edit?postId=post-b",
                null,
                "/app/blog/edit?postId=post-b",
                "/app/home"), "Stale self-referencing URL falls back safely");
        expect("/app/blog?mine=1", AccessDeniedNavigationPolicy.resolveBackUrl(
                "/app/blog/edit?postId=post-b",
                null,
                "/app/blog?mine=1",
                "/app/home"), "Previous valid page remains usable");
    }

    private static User user(String id, Role role) {
        User user = new User();
        user.setUserId(id);
        user.setRole(role);
        return user;
    }

    private static Post post(User owner, PostStatus status) {
        Post post = new Post();
        post.setUserCreated(owner);
        post.setStatus(status);
        return post;
    }

    private static void expect(
            boolean expected,
            boolean actual,
            String scenario) {
        assertions++;
        if (actual != expected) {
            throw new AssertionError(scenario + ": expected "
                    + expected + " but was " + actual);
        }
    }

    private static void expect(
            String expected,
            String actual,
            String scenario) {
        assertions++;
        if (!expected.equals(actual)) {
            throw new AssertionError(scenario + ": expected "
                    + expected + " but was " + actual);
        }
    }
}
