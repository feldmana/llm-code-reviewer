package com.ai.reviewer.integration.bitbucket;

import com.ai.reviewer.model.ReviewComment;

import java.util.List;

public class BitbucketCommentService {

    private final BitbucketClient client;

    public BitbucketCommentService(BitbucketClient client) {
        this.client = client;
    }

    public void publish(List<ReviewComment> comments,
                        String workspace,
                        String repo,
                        String prId) {

        for (ReviewComment c : comments) {

            String formatted = format(c);

            client.postComment(workspace, repo, prId, formatted);
        }
    }

    private String format(ReviewComment c) {

        return """
        📄 %s:%d
        ⚠ %s
        💬 %s
        💡 %s
        """.formatted(
                c.file,
                c.line,
                c.severity,
                c.message,
                c.suggestion
        );
    }
}