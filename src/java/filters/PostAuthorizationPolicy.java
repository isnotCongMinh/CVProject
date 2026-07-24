package filters;

import enums.PostStatus;
import enums.Role;
import model.Post;
import model.User;

public final class PostAuthorizationPolicy {

    private PostAuthorizationPolicy() {
    }

    public static boolean canView(Post post, User user) {
        if (post == null) {
            return false;
        }
        return post.getStatus() == PostStatus.APPROVE
                || canManage(post, user);
    }

    public static boolean canManage(Post post, User user) {
        if (post == null || user == null) {
            return false;
        }
        return user.getRole() == Role.SYSTEM_ADMIN || isOwner(post, user);
    }

    public static boolean isOwner(Post post, User user) {
        return post != null
                && post.getUserCreated() != null
                && user != null
                && user.getUserId() != null
                && user.getUserId().equals(
                        post.getUserCreated().getUserId());
    }
}
